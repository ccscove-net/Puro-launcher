package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    // Memory-bounded icon cache (max 160 icons at 96x96px) for zero-lag scrolling & low battery use
    private val iconCache = LruCache<String, ImageBitmap>(160)

    suspend fun loadInstalledApps(forceRefreshIcons: Boolean = false): List<InstalledApp> =
        withContext(Dispatchers.IO) {
            if (forceRefreshIcons) {
                iconCache.evictAll()
            }
            val pm = context.packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    launcherIntent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            }

            val selfPackage = context.packageName
            val seenPackages = HashSet<String>(resolveInfos.size)
            val apps = ArrayList<InstalledApp>(resolveInfos.size)

            for (info in resolveInfos) {
                val activityInfo = info.activityInfo ?: continue
                val pkg = activityInfo.packageName ?: continue
                if (pkg == selfPackage || !seenPackages.add(pkg)) continue

                val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrEmpty() }
                    ?: pkg

                val cachedIcon = iconCache.get(pkg) ?: runCatching {
                    val drawable = info.loadIcon(pm)
                    drawableToCleanSilhouette(drawable, 96)?.asImageBitmap()?.also {
                        iconCache.put(pkg, it)
                    }
                }.getOrNull()

                apps.add(
                    InstalledApp(
                        packageName = pkg,
                        activityName = activityInfo.name,
                        label = label,
                        iconBitmap = cachedIcon
                    )
                )
            }

            apps.sortWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
            apps
        }

    fun getCachedIcon(packageName: String): ImageBitmap? = iconCache.get(packageName)

    private fun drawableToCleanSilhouette(drawable: Drawable, sizePx: Int): Bitmap? {
        val rawBitmap = renderDrawable(drawable, sizePx) ?: return null
        return convertToPureBlackSilhouette(rawBitmap)
    }

    private fun renderDrawable(drawable: Drawable, sizePx: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            drawable is AdaptiveIconDrawable
        ) {
            drawable.monochrome?.let { mono ->
                val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                mono.setBounds(0, 0, sizePx, sizePx)
                mono.draw(canvas)
                return bmp
            }
        }

        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            val bmp = drawable.bitmap
            return if (bmp.width == sizePx && bmp.height == sizePx) {
                bmp.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                Bitmap.createScaledBitmap(bmp, sizePx, sizePx, true)
            }
        }

        val targetDrawable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            drawable is AdaptiveIconDrawable
        ) {
            drawable.foreground ?: drawable
        } else {
            drawable
        }

        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        targetDrawable.setBounds(0, 0, sizePx, sizePx)
        targetDrawable.draw(canvas)
        return bitmap
    }

    /**
     * Converts any app icon bitmap into a crisp alpha-masked pure black silhouette
     * so 3D extrusion & studio lighting apply cleanly on pure white backgrounds.
     */
    private fun convertToPureBlackSilhouette(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        // Check if corners are opaque (legacy square icons); if so, strip solid background color
        val cornerIndices = intArrayOf(0, w - 1, (h - 1) * w, h * w - 1)
        val opaqueCorners = cornerIndices.count { Color.alpha(pixels[it]) > 220 }
        val bgSample = pixels[0]
        val bgR = Color.red(bgSample)
        val bgG = Color.green(bgSample)
        val bgB = Color.blue(bgSample)
        val stripUniformBg = opaqueCorners >= 3

        val out = IntArray(w * h)
        for (i in pixels.indices) {
            val px = pixels[i]
            val a = Color.alpha(px)
            if (a < 18) {
                out[i] = Color.TRANSPARENT
                continue
            }

            val r = Color.red(px)
            val g = Color.green(px)
            val b = Color.blue(px)

            if (stripUniformBg) {
                val colorDist = abs(r - bgR) + abs(g - bgG) + abs(b - bgB)
                if (colorDist < 42) {
                    out[i] = Color.TRANSPARENT
                    continue
                }
            }

            // Preserve crisp alpha edges and render strictly in pure black (#050507)
            val finalAlpha = a.coerceIn(0, 255)
            out[i] = Color.argb(finalAlpha, 5, 5, 7)
        }

        // Fallback if stripping removed too much (e.g., monochrome gradient icon)
        val nonTransparent = out.count { Color.alpha(it) > 64 }
        if (nonTransparent < (w * h) / 40) {
            for (i in pixels.indices) {
                val px = pixels[i]
                val a = Color.alpha(px)
                val lum = (0.299 * Color.red(px) + 0.587 * Color.green(px) + 0.114 * Color.blue(px))
                val sculptedAlpha = ((255.0 - lum) * (a / 255.0)).roundToInt().coerceIn(0, 255)
                out[i] = if (sculptedAlpha < 20) Color.TRANSPARENT else Color.argb(sculptedAlpha, 5, 5, 7)
            }
        }

        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }
}
