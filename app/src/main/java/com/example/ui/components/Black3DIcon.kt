package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.AccessAlarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwipeDown
import androidx.compose.material.icons.rounded.SwipeLeft
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.SwipeUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.GestureAction
import com.example.data.GestureTrigger
import com.example.data.Icon3DStyle
import com.example.data.QuickFunctionType
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite

fun QuickFunctionType.toVectorIcon(isTorchOn: Boolean = false): ImageVector = when (this) {
    QuickFunctionType.PHONE -> Icons.Rounded.Call
    QuickFunctionType.MESSAGES -> Icons.Rounded.ChatBubble
    QuickFunctionType.CAMERA -> Icons.Rounded.PhotoCamera
    QuickFunctionType.TORCH -> if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff
    QuickFunctionType.ALARMS -> Icons.Rounded.AccessAlarm
    QuickFunctionType.BROWSER -> Icons.Rounded.Public
    QuickFunctionType.CALCULATOR -> Icons.Rounded.Calculate
    QuickFunctionType.SYSTEM_SETTINGS -> Icons.Rounded.Settings
}

fun GestureTrigger.toVectorIcon(): ImageVector = when (this) {
    GestureTrigger.SWIPE_UP -> Icons.Rounded.SwipeUp
    GestureTrigger.SWIPE_DOWN -> Icons.Rounded.SwipeDown
    GestureTrigger.SWIPE_LEFT -> Icons.Rounded.SwipeLeft
    GestureTrigger.SWIPE_RIGHT -> Icons.Rounded.SwipeRight
    GestureTrigger.DOUBLE_TAP -> Icons.Rounded.TouchApp
    GestureTrigger.LONG_PRESS -> Icons.Rounded.TouchApp
}

fun GestureAction.toVectorIcon(isTorchOn: Boolean = false): ImageVector = when (this) {
    GestureAction.OPEN_DRAWER -> Icons.Rounded.Apps
    GestureAction.QUICK_SEARCH -> Icons.Rounded.Search
    GestureAction.TOGGLE_TORCH -> if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff
    GestureAction.OPEN_CAMERA -> Icons.Rounded.PhotoCamera
    GestureAction.OPEN_PHONE -> Icons.Rounded.Call
    GestureAction.OPEN_MESSAGES -> Icons.Rounded.ChatBubble
    GestureAction.OPEN_ALARMS -> Icons.Rounded.AccessAlarm
    GestureAction.EXPAND_NOTIFICATIONS -> Icons.Rounded.Notifications
    GestureAction.OPEN_HIDDEN_APPS -> Icons.Rounded.VisibilityOff
    GestureAction.OPEN_LAUNCHER_SETTINGS -> Icons.Rounded.Settings
    GestureAction.LAUNCH_APP -> Icons.AutoMirrored.Rounded.List
    GestureAction.NONE -> Icons.Rounded.Close
}

/**
 * Renders every icon strictly in pure 3D sculpted obsidian black on pure #FFFFFF white.
 * Uses multi-layer physical extrusion, ambient contact shadow, and satin studio rim sheen.
 */
@Composable
fun Black3DIcon(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    style: Icon3DStyle = Icon3DStyle.KEYCAP_3D,
    vectorIcon: ImageVector? = null,
    appBitmap: ImageBitmap? = null,
    contentDescription: String? = null,
    isPressed: Boolean = false,
    isActiveHighlight: Boolean = false
) {
    val pressOffsetY by animateDpAsState(
        targetValue = if (isPressed) 1.8.dp else 0.dp,
        animationSpec = spring(stiffness = 750f, dampingRatio = 0.78f),
        label = "black_3d_press"
    )

    val isTileMode = style == Icon3DStyle.KEYCAP_3D
    val glyphSize = if (isTileMode) size * 0.52f else size * 0.68f
    val glyphBaseOffsetY = if (isTileMode) (-1).dp else 0.dp

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (isTileMode) {
            // Pure white porcelain 3D architectural tile with soft ambient shadow & crisp hairline
            Canvas(modifier = Modifier.size(size)) {
                val w = this.size.width
                val h = this.size.height
                val extrude = 2.5.dp.toPx()
                val faceH = h - extrude
                val corner = CornerRadius(w * 0.28f, w * 0.28f)
                val pressPx = pressOffsetY.toPx()

                // Ambient diffused drop shadow on #FFFFFF canvas
                drawRoundRect(
                    color = Color(0x14000000),
                    topLeft = Offset(1.dp.toPx(), extrude + 2.5.dp.toPx()),
                    size = Size(w - 2.dp.toPx(), faceH),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = Color(0x1A000000),
                    topLeft = Offset(0.5.dp.toPx(), extrude + 1.dp.toPx()),
                    size = Size(w - 1.dp.toPx(), faceH),
                    cornerRadius = corner
                )

                // Porcelain white lower bevel lip
                drawRoundRect(
                    color = Color(0xFFE7E7EE),
                    topLeft = Offset(0f, extrude),
                    size = Size(w, faceH),
                    cornerRadius = corner
                )

                // Pure #FFFFFF top porcelain face
                drawRoundRect(
                    color = PureWhite,
                    topLeft = Offset(0f, pressPx),
                    size = Size(w, faceH),
                    cornerRadius = corner
                )

                // Crisp architectural border (stronger pure black ring if active/highlighted)
                drawRoundRect(
                    color = if (isActiveHighlight) PureBlack else Color(0xFFE5E5EC),
                    topLeft = Offset(0.5.dp.toPx(), pressPx + 0.5.dp.toPx()),
                    size = Size(w - 1.dp.toPx(), faceH - 1.dp.toPx()),
                    cornerRadius = corner,
                    style = Stroke(width = if (isActiveHighlight) 1.5.dp.toPx() else 1.dp.toPx())
                )

                // Minimal pure-black active dot indicator
                if (isActiveHighlight) {
                    drawCircle(
                        color = PureBlack,
                        radius = 2.2.dp.toPx(),
                        center = Offset(w - 7.dp.toPx(), pressPx + 7.dp.toPx())
                    )
                }
            }
        } else if (isActiveHighlight) {
            // Minimal subtle black active dot for frameless mode
            Canvas(modifier = Modifier.size(size)) {
                drawCircle(
                    color = PureBlack,
                    radius = 2.2.dp.toPx(),
                    center = Offset(this.size.width - 5.dp.toPx(), 5.dp.toPx())
                )
            }
        }

        // Multi-layer 3D Sculpted Pure Black Icon (for both Vector glyphs & App silhouettes)
        val depthScale = if (isTileMode) 1.0f else 1.35f

        // Layer 1: Soft grounded shadow directly beneath the black 3D icon
        SculptedGlyphLayer(
            vectorIcon = vectorIcon,
            appBitmap = appBitmap,
            contentDescription = null,
            tint = Color(0x28000000),
            modifier = Modifier
                .offset(
                    x = (1.8f * depthScale).dp,
                    y = glyphBaseOffsetY + pressOffsetY + (2.6f * depthScale).dp
                )
                .size(glyphSize)
        )

        // Layer 2: Deep 3D back extrusion bevel (creates physical obsidian thickness)
        SculptedGlyphLayer(
            vectorIcon = vectorIcon,
            appBitmap = appBitmap,
            contentDescription = null,
            tint = Color(0xFF2B2B32),
            modifier = Modifier
                .offset(
                    x = (1.1f * depthScale).dp,
                    y = glyphBaseOffsetY + pressOffsetY + (1.6f * depthScale).dp
                )
                .size(glyphSize)
        )

        // Layer 3: Mid 3D extrusion step
        SculptedGlyphLayer(
            vectorIcon = vectorIcon,
            appBitmap = appBitmap,
            contentDescription = null,
            tint = Color(0xFF141418),
            modifier = Modifier
                .offset(
                    x = (0.55f * depthScale).dp,
                    y = glyphBaseOffsetY + pressOffsetY + (0.8f * depthScale).dp
                )
                .size(glyphSize)
        )

        // Layer 4: Primary sculpted pure black face with satin top-left studio highlight sheen
        SculptedGlyphLayer(
            vectorIcon = vectorIcon,
            appBitmap = appBitmap,
            contentDescription = contentDescription,
            tint = ObsidianBlack,
            modifier = Modifier
                .offset(y = glyphBaseOffsetY + pressOffsetY)
                .size(glyphSize)
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF3E3E48),
                                Color(0xFF0A0A0C),
                                Color(0xFF000000)
                            ),
                            start = Offset.Zero,
                            end = Offset(this.size.width, this.size.height)
                        ),
                        blendMode = BlendMode.SrcAtop
                    )
                }
        )
    }
}

@Composable
private fun SculptedGlyphLayer(
    vectorIcon: ImageVector?,
    appBitmap: ImageBitmap?,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier
) {
    when {
        vectorIcon != null -> {
            Icon(
                imageVector = vectorIcon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = modifier
            )
        }
        appBitmap != null -> {
            Image(
                bitmap = appBitmap,
                contentDescription = contentDescription,
                colorFilter = ColorFilter.tint(tint, blendMode = BlendMode.SrcIn),
                contentScale = ContentScale.Fit,
                modifier = modifier
            )
        }
    }
}
