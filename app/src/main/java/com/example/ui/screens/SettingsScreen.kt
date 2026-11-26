package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HomeLayoutMode
import com.example.data.Icon3DStyle
import com.example.ui.components.Black3DIcon
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryInk
import com.example.ui.theme.SoftWhiteSurface
import com.example.ui.viewmodel.CloudSyncState
import com.example.ui.viewmodel.LauncherUiState

@Composable
fun SettingsScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onOpenSystemAppDetails: () -> Unit,
    onOpenOrganize: () -> Unit,
    onOpenHiddenApps: () -> Unit,
    onOpenGestures: () -> Unit,
    onSelectLayoutMode: (HomeLayoutMode) -> Unit,
    onSelectIcon3DStyle: (Icon3DStyle) -> Unit,
    onToggleShowBattery: (Boolean) -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onToggleGridLabels: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler(onBack = onBack)
    val prefs = state.preferences

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = ObsidianBlack
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Configuración",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ObsidianBlack
                    )
                    Text(
                        text = "Puro Launcher · Blanco y 3D Negro",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Honor X7d / MagicOS Default Launcher & Battery Card
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SoftWhiteSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Black3DIcon(
                                    size = 44.dp,
                                    style = prefs.icon3DStyle,
                                    vectorIcon = Icons.Rounded.PhoneAndroid,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Honor X7d · Activación",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ObsidianBlack
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (state.isDefaultHome) PureBlack else MutedInk
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (state.isDefaultHome) {
                                                "Launcher predeterminado activo"
                                            } else {
                                                "Aún no es pantalla de inicio"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SecondaryInk
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "1. Pulsa el botón inferior y elige Puro Launcher.\n" +
                                    "2. En MagicOS (Honor X7d): Ajustes > Batería > Inicio de aplicaciones > activa gestión manual para mantener respuesta instantánea.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryInk
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    onClick = onRequestDefaultLauncher,
                                    shape = RoundedCornerShape(14.dp),
                                    color = PureWhite,
                                    shadowElevation = 2.dp,
                                    border = BorderStroke(1.5.dp, PureBlack),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_set_default_home")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Home,
                                            contentDescription = null,
                                            tint = PureBlack,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (state.isDefaultHome) "Cambiar inicio" else "Activar inicio",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureBlack
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onOpenSystemAppDetails,
                                    shape = RoundedCornerShape(14.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Text(
                                        text = "Ajustes app",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ObsidianBlack,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Navigation Links to Organize / Hidden / Gestures
                item {
                    SectionLabel("GESTIÓN Y SIN DISTRACCIONES")
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SoftWhiteSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            SettingsNavRow(
                                icon = Icons.Rounded.Tune,
                                title = "Organizar acceso rápido",
                                subtitle = "${prefs.favorites.size} funciones y apps fijadas",
                                style = prefs.icon3DStyle,
                                testTag = "settings_nav_organize",
                                onClick = onOpenOrganize
                            )
                            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 14.dp))
                            SettingsNavRow(
                                icon = Icons.Rounded.VisibilityOff,
                                title = "Aplicaciones ocultas",
                                subtitle = "${state.hiddenApps.size} ocultas actualmente",
                                style = prefs.icon3DStyle,
                                testTag = "settings_nav_hidden",
                                onClick = onOpenHiddenApps
                            )
                            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 14.dp))
                            SettingsNavRow(
                                icon = Icons.Rounded.Gesture,
                                title = "Gestos personalizables",
                                subtitle = "Deslizamientos, doble toque y pulsación larga",
                                style = prefs.icon3DStyle,
                                testTag = "settings_nav_gestures",
                                onClick = onOpenGestures
                            )
                        }
                    }
                }

                // 3D Black Icon Style Picker
                item {
                    SectionLabel("ICONOS 3D EN NEGRO")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon3DStyle.entries.forEach { style ->
                            val selected = prefs.icon3DStyle == style
                            Surface(
                                onClick = { onSelectIcon3DStyle(style) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) PureWhite else SoftWhiteSurface,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) ObsidianBlack else HairlineBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_icon_style_${style.key}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Black3DIcon(
                                        size = 52.dp,
                                        style = style,
                                        vectorIcon = Icons.Rounded.FlashlightOn,
                                        contentDescription = style.label
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ObsidianBlack
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = style.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SecondaryInk,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }

                // Home Layout Mode & Display Toggles
                item {
                    SectionLabel("DISEÑO DE PANTALLA PRINCIPAL")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeLayoutMode.entries.forEach { mode ->
                            val selected = prefs.layoutMode == mode
                            Surface(
                                onClick = { onSelectLayoutMode(mode) },
                                shape = RoundedCornerShape(14.dp),
                                color = PureWhite,
                                shadowElevation = if (selected) 2.dp else 0.dp,
                                border = BorderStroke(
                                    width = if (selected) 1.8.dp else 1.dp,
                                    color = if (selected) PureBlack else HairlineBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_layout_${mode.key}")
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) PureBlack else SecondaryInk,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SoftWhiteSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            SettingsSwitchRow(
                                title = "Mostrar porcentaje de batería",
                                subtitle = "Lectura pasiva sin consumo extra",
                                checked = prefs.showBatteryPercent,
                                onCheckedChange = onToggleShowBattery
                            )
                            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 14.dp))
                            SettingsSwitchRow(
                                title = "Reloj formato 24 horas",
                                subtitle = "Sincronizado solo por evento del sistema",
                                checked = prefs.use24HourClock,
                                onCheckedChange = onToggle24HourClock
                            )
                            if (prefs.layoutMode == HomeLayoutMode.GRID_3D) {
                                HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 14.dp))
                                SettingsSwitchRow(
                                    title = "Mostrar nombres en cuadrícula 3D",
                                    subtitle = "Desactívalo para máxima pureza visual",
                                    checked = prefs.showGridLabels,
                                    onCheckedChange = onToggleGridLabels
                                )
                            }
                        }
                    }
                }

                // Battery Optimization Telemetry Summary
                item {
                    SectionLabel("OPTIMIZACIÓN DE BATERÍA")
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SoftWhiteSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Black3DIcon(
                                size = 40.dp,
                                style = prefs.icon3DStyle,
                                vectorIcon = Icons.Rounded.BatterySaver,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Consumo energético mínimo",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ObsidianBlack
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "• Cero servicios en segundo plano y sincronización ligera bajo demanda.\n" +
                                        "• El reloj solo se actualiza al cambiar el minuto (TIME_TICK) mientras estás en inicio.\n" +
                                        "• Caché ligera de iconos monocromáticos (96px) para fluidez sin uso continuo de GPU.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SecondaryInk
                                )
                            }
                        }
                    }
                }

                // Firebase Cloud Backup & Account Card
                item {
                    SectionLabel("RESPALDO EN LA NUBE (FIREBASE)")
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PureWhite,
                        shadowElevation = 1.dp,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Black3DIcon(
                                    size = 42.dp,
                                    style = prefs.icon3DStyle,
                                    vectorIcon = when (state.cloudSyncState) {
                                        is CloudSyncState.Synced -> Icons.Rounded.CloudDone
                                        else -> Icons.Rounded.CloudSync
                                    },
                                    contentDescription = "Estado de nube"
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = state.userEmail ?: "Cuenta Google conectada",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ObsidianBlack
                                    )
                                    val syncSubtitle = when (val cs = state.cloudSyncState) {
                                        CloudSyncState.Loading -> "Sincronizando perfil..."
                                        is CloudSyncState.Synced -> "Sincronizado en tiempo real"
                                        is CloudSyncState.Error -> cs.message
                                    }
                                    Text(
                                        text = syncSubtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SecondaryInk
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    onClick = onSyncNow,
                                    shape = RoundedCornerShape(14.dp),
                                    color = PureWhite,
                                    shadowElevation = 1.dp,
                                    border = BorderStroke(1.4.dp, PureBlack),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_cloud_sync")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Sync,
                                            contentDescription = null,
                                            tint = PureBlack,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Sincronizar",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureBlack
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onSignOut,
                                    shape = RoundedCornerShape(14.dp),
                                    color = PureWhite,
                                    border = BorderStroke(1.dp, HairlineBorder),
                                    modifier = Modifier.testTag("settings_sign_out")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = null,
                                            tint = PureBlack,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Salir",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = SecondaryInk,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
    )
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    style: Icon3DStyle,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Black3DIcon(
            size = 38.dp,
            style = style,
            vectorIcon = icon,
            contentDescription = title
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianBlack
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MutedInk
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianBlack
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedInk
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureBlack,
                checkedTrackColor = PureWhite,
                checkedBorderColor = PureBlack,
                uncheckedThumbColor = MutedInk,
                uncheckedTrackColor = PureWhite,
                uncheckedBorderColor = HairlineBorder
            )
        )
    }
}
