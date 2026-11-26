package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "puro_launcher_prefs"
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITES = stringPreferencesKey("favorites_v1")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages_v1")
        val GESTURES = stringPreferencesKey("gestures_v1")
        val LAYOUT_MODE = stringPreferencesKey("layout_mode_v1")
        val ICON_3D_STYLE = stringPreferencesKey("icon_3d_style_v1")
        val SHOW_BATTERY = booleanPreferencesKey("show_battery_v1")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock_v1")
        val SHOW_GRID_LABELS = booleanPreferencesKey("show_grid_labels_v1")
        val HONOR_GUIDE_DISMISSED = booleanPreferencesKey("honor_guide_dismissed_v1")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.launcherDataStore.data.map { prefs ->
        val rawFavs = prefs[Keys.FAVORITES]
        val favorites = if (rawFavs == null) {
            LauncherPreferences.defaultFavorites()
        } else {
            decodeFavorites(rawFavs)
        }

        val rawGestures = prefs[Keys.GESTURES]
        val gestures = if (rawGestures == null) {
            LauncherPreferences.defaultGestures()
        } else {
            decodeGestures(rawGestures)
        }

        LauncherPreferences(
            favorites = favorites,
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            gestures = gestures,
            layoutMode = HomeLayoutMode.fromKey(prefs[Keys.LAYOUT_MODE]),
            icon3DStyle = Icon3DStyle.fromKey(prefs[Keys.ICON_3D_STYLE]),
            showBatteryPercent = prefs[Keys.SHOW_BATTERY] ?: true,
            use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: true,
            showGridLabels = prefs[Keys.SHOW_GRID_LABELS] ?: true,
            honorGuideDismissed = prefs[Keys.HONOR_GUIDE_DISMISSED] ?: false
        )
    }

    suspend fun saveFavorites(favorites: List<FavoriteSlot>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.FAVORITES] = encodeFavorites(favorites)
        }
    }

    suspend fun setAppHidden(packageName: String, hidden: Boolean) {
        context.launcherDataStore.edit { prefs ->
            val current = prefs[Keys.HIDDEN_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (hidden) {
                current.add(packageName)
            } else {
                current.remove(packageName)
            }
            prefs[Keys.HIDDEN_PACKAGES] = current
        }
    }

    suspend fun saveGesture(binding: GestureBinding) {
        context.launcherDataStore.edit { prefs ->
            val current = prefs[Keys.GESTURES]?.let { decodeGestures(it) }
                ?: LauncherPreferences.defaultGestures()
            val updated = current.toMutableMap()
            updated[binding.trigger] = binding
            prefs[Keys.GESTURES] = encodeGestures(updated)
        }
    }

    suspend fun resetDefaultGestures() {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.GESTURES] = encodeGestures(LauncherPreferences.defaultGestures())
        }
    }

    suspend fun setLayoutMode(mode: HomeLayoutMode) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.LAYOUT_MODE] = mode.key
        }
    }

    suspend fun setIcon3DStyle(style: Icon3DStyle) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ICON_3D_STYLE] = style.key
        }
    }

    suspend fun setShowBatteryPercent(show: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_BATTERY] = show
        }
    }

    suspend fun setUse24HourClock(use24h: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.USE_24H_CLOCK] = use24h
        }
    }

    suspend fun setShowGridLabels(show: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_GRID_LABELS] = show
        }
    }

    suspend fun dismissHonorGuide() {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.HONOR_GUIDE_DISMISSED] = true
        }
    }

    suspend fun applyCloudPreferences(cloudPrefs: LauncherPreferences) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.FAVORITES] = encodeFavorites(cloudPrefs.favorites)
            prefs[Keys.HIDDEN_PACKAGES] = cloudPrefs.hiddenPackages
            prefs[Keys.GESTURES] = encodeGestures(cloudPrefs.gestures)
            prefs[Keys.LAYOUT_MODE] = cloudPrefs.layoutMode.key
            prefs[Keys.ICON_3D_STYLE] = cloudPrefs.icon3DStyle.key
            prefs[Keys.SHOW_BATTERY] = cloudPrefs.showBatteryPercent
            prefs[Keys.USE_24H_CLOCK] = cloudPrefs.use24HourClock
            prefs[Keys.SHOW_GRID_LABELS] = cloudPrefs.showGridLabels
        }
    }

    private fun encodeFavorites(list: List<FavoriteSlot>): String {
        if (list.isEmpty()) return ""
        return list.joinToString(separator = "\n") { slot ->
            listOf(
                Uri.encode(slot.id),
                slot.kind.name,
                Uri.encode(slot.label),
                Uri.encode(slot.subtitle),
                Uri.encode(slot.functionType?.id.orEmpty()),
                Uri.encode(slot.packageName.orEmpty())
            ).joinToString("|")
        }
    }

    private fun decodeFavorites(raw: String): List<FavoriteSlot> {
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size < 6) return@mapNotNull null
                val id = Uri.decode(parts[0])
                val kind = runCatching { FavoriteKind.valueOf(parts[1]) }.getOrNull()
                    ?: return@mapNotNull null
                val label = Uri.decode(parts[2])
                val subtitle = Uri.decode(parts[3])
                val fnId = Uri.decode(parts[4]).takeIf { it.isNotBlank() }
                val pkg = Uri.decode(parts[5]).takeIf { it.isNotBlank() }
                FavoriteSlot(
                    id = id,
                    kind = kind,
                    label = label,
                    subtitle = subtitle,
                    functionType = fnId?.let { QuickFunctionType.fromId(it) },
                    packageName = pkg
                )
            }
            .toList()
    }

    private fun encodeGestures(map: Map<GestureTrigger, GestureBinding>): String {
        return GestureTrigger.entries.joinToString("\n") { trigger ->
            val binding = map[trigger]
                ?: LauncherPreferences.defaultGestures()[trigger]
                ?: GestureBinding(trigger, GestureAction.NONE)
            listOf(
                trigger.key,
                binding.action.key,
                Uri.encode(binding.targetPackageName.orEmpty()),
                Uri.encode(binding.targetAppLabel.orEmpty())
            ).joinToString("|")
        }
    }

    private fun decodeGestures(raw: String): Map<GestureTrigger, GestureBinding> {
        val result = LauncherPreferences.defaultGestures().toMutableMap()
        raw.lineSequence()
            .filter { it.isNotBlank() }
            .forEach { line ->
                val parts = line.split("|")
                if (parts.size >= 2) {
                    val trigger = GestureTrigger.fromKey(parts[0]) ?: return@forEach
                    val action = GestureAction.fromKey(parts[1])
                    val pkg = parts.getOrNull(2)?.let { Uri.decode(it) }?.takeIf { it.isNotBlank() }
                    val appLabel = parts.getOrNull(3)?.let { Uri.decode(it) }?.takeIf { it.isNotBlank() }
                    result[trigger] = GestureBinding(
                        trigger = trigger,
                        action = action,
                        targetPackageName = pkg,
                        targetAppLabel = appLabel
                    )
                }
            }
        return result
    }
}
