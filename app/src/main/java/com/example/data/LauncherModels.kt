package com.example.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

enum class QuickFunctionType(
    val id: String,
    val label: String,
    val subtitle: String
) {
    PHONE("fn_phone", "Teléfono", "Llamadas y teclado"),
    MESSAGES("fn_messages", "Mensajes", "SMS y chats"),
    CAMERA("fn_camera", "Cámara", "Captura instantánea"),
    TORCH("fn_torch", "Linterna", "Flash LED rápido"),
    ALARMS("fn_alarms", "Reloj y alarmas", "Despertador"),
    BROWSER("fn_browser", "Navegador", "Internet"),
    CALCULATOR("fn_calculator", "Calculadora", "Cálculos rápidos"),
    SYSTEM_SETTINGS("fn_sys_settings", "Ajustes del teléfono", "Sistema Honor / Android");

    companion object {
        fun fromId(id: String): QuickFunctionType? = entries.find { it.id == id }
    }
}

enum class FavoriteKind {
    FUNCTION,
    APP
}

@Immutable
data class FavoriteSlot(
    val id: String,
    val kind: FavoriteKind,
    val label: String,
    val subtitle: String = "",
    val functionType: QuickFunctionType? = null,
    val packageName: String? = null
)

@Immutable
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val iconBitmap: ImageBitmap? = null
)

enum class GestureTrigger(
    val key: String,
    val title: String,
    val description: String
) {
    SWIPE_UP("swipe_up", "Deslizar hacia arriba", "Desde la pantalla principal"),
    SWIPE_DOWN("swipe_down", "Deslizar hacia abajo", "En la zona superior o fondo blanco"),
    SWIPE_LEFT("swipe_left", "Deslizar a la izquierda", "Movimiento horizontal rápido"),
    SWIPE_RIGHT("swipe_right", "Deslizar a la derecha", "Movimiento horizontal rápido"),
    DOUBLE_TAP("double_tap", "Doble toque", "En cualquier zona libre del fondo"),
    LONG_PRESS("long_press", "Pulsación larga", "Mantener pulsado el fondo blanco");

    companion object {
        fun fromKey(key: String): GestureTrigger? = entries.find { it.key == key }
    }
}

enum class GestureAction(
    val key: String,
    val title: String
) {
    OPEN_DRAWER("open_drawer", "Abrir todas las apps"),
    QUICK_SEARCH("quick_search", "Búsqueda rápida de apps"),
    TOGGLE_TORCH("toggle_torch", "Encender / Apagar linterna"),
    OPEN_CAMERA("open_camera", "Abrir Cámara"),
    OPEN_PHONE("open_phone", "Abrir Teléfono"),
    OPEN_MESSAGES("open_messages", "Abrir Mensajes"),
    OPEN_ALARMS("open_alarms", "Abrir Reloj y alarmas"),
    EXPAND_NOTIFICATIONS("expand_notifications", "Bajar panel de notificaciones"),
    OPEN_HIDDEN_APPS("open_hidden_apps", "Ver aplicaciones ocultas"),
    OPEN_LAUNCHER_SETTINGS("open_settings", "Abrir configuración de Puro"),
    LAUNCH_APP("launch_app", "Abrir una app específica"),
    NONE("none", "Desactivado");

    companion object {
        fun fromKey(key: String): GestureAction = entries.find { it.key == key } ?: NONE
    }
}

@Immutable
data class GestureBinding(
    val trigger: GestureTrigger,
    val action: GestureAction,
    val targetPackageName: String? = null,
    val targetAppLabel: String? = null
)

enum class HomeLayoutMode(val key: String, val label: String) {
    MINIMAL_LIST("list", "Lista minimalista"),
    GRID_3D("grid", "Cuadrícula 3D");

    companion object {
        fun fromKey(key: String?): HomeLayoutMode =
            entries.find { it.key == key } ?: MINIMAL_LIST
    }
}

enum class Icon3DStyle(val key: String, val label: String, val description: String) {
    KEYCAP_3D(
        "keycap",
        "Porcelana · 3D Negro",
        "Base blanca arquitectónica con icono 3D en negro satinado"
    ),
    SCULPTED_EMBOSS(
        "emboss",
        "3D Negro Puro",
        "Icono negro esculpido en 3D directo sobre el fondo blanco"
    );

    companion object {
        fun fromKey(key: String?): Icon3DStyle =
            entries.find { it.key == key } ?: KEYCAP_3D
    }
}

@Immutable
data class LauncherPreferences(
    val favorites: List<FavoriteSlot> = defaultFavorites(),
    val hiddenPackages: Set<String> = emptySet(),
    val gestures: Map<GestureTrigger, GestureBinding> = defaultGestures(),
    val layoutMode: HomeLayoutMode = HomeLayoutMode.MINIMAL_LIST,
    val icon3DStyle: Icon3DStyle = Icon3DStyle.KEYCAP_3D,
    val showBatteryPercent: Boolean = true,
    val use24HourClock: Boolean = true,
    val showGridLabels: Boolean = true,
    val honorGuideDismissed: Boolean = false
) {
    companion object {
        fun defaultFavorites(): List<FavoriteSlot> = listOf(
            FavoriteSlot(
                id = QuickFunctionType.PHONE.id,
                kind = FavoriteKind.FUNCTION,
                label = QuickFunctionType.PHONE.label,
                subtitle = QuickFunctionType.PHONE.subtitle,
                functionType = QuickFunctionType.PHONE
            ),
            FavoriteSlot(
                id = QuickFunctionType.MESSAGES.id,
                kind = FavoriteKind.FUNCTION,
                label = QuickFunctionType.MESSAGES.label,
                subtitle = QuickFunctionType.MESSAGES.subtitle,
                functionType = QuickFunctionType.MESSAGES
            ),
            FavoriteSlot(
                id = QuickFunctionType.CAMERA.id,
                kind = FavoriteKind.FUNCTION,
                label = QuickFunctionType.CAMERA.label,
                subtitle = QuickFunctionType.CAMERA.subtitle,
                functionType = QuickFunctionType.CAMERA
            ),
            FavoriteSlot(
                id = QuickFunctionType.TORCH.id,
                kind = FavoriteKind.FUNCTION,
                label = QuickFunctionType.TORCH.label,
                subtitle = QuickFunctionType.TORCH.subtitle,
                functionType = QuickFunctionType.TORCH
            ),
            FavoriteSlot(
                id = QuickFunctionType.ALARMS.id,
                kind = FavoriteKind.FUNCTION,
                label = QuickFunctionType.ALARMS.label,
                subtitle = QuickFunctionType.ALARMS.subtitle,
                functionType = QuickFunctionType.ALARMS
            ),
            FavoriteSlot(
                id = QuickFunctionType.BROWSER.id,
                kind = FavoriteKind.FUNCTION,
                label = QuickFunctionType.BROWSER.label,
                subtitle = QuickFunctionType.BROWSER.subtitle,
                functionType = QuickFunctionType.BROWSER
            )
        )

        fun defaultGestures(): Map<GestureTrigger, GestureBinding> = mapOf(
            GestureTrigger.SWIPE_UP to GestureBinding(GestureTrigger.SWIPE_UP, GestureAction.OPEN_DRAWER),
            GestureTrigger.SWIPE_DOWN to GestureBinding(GestureTrigger.SWIPE_DOWN, GestureAction.QUICK_SEARCH),
            GestureTrigger.SWIPE_LEFT to GestureBinding(GestureTrigger.SWIPE_LEFT, GestureAction.OPEN_CAMERA),
            GestureTrigger.SWIPE_RIGHT to GestureBinding(GestureTrigger.SWIPE_RIGHT, GestureAction.OPEN_PHONE),
            GestureTrigger.DOUBLE_TAP to GestureBinding(GestureTrigger.DOUBLE_TAP, GestureAction.TOGGLE_TORCH),
            GestureTrigger.LONG_PRESS to GestureBinding(GestureTrigger.LONG_PRESS, GestureAction.OPEN_LAUNCHER_SETTINGS)
        )
    }
}
