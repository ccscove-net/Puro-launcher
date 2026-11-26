package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FavoriteKind
import com.example.data.FavoriteSlot
import com.example.data.GestureTrigger
import com.example.data.HomeLayoutMode
import com.example.data.Icon3DStyle
import com.example.data.QuickFunctionType
import com.example.ui.components.Black3DIcon
import com.example.ui.components.toVectorIcon
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryInk
import com.example.ui.viewmodel.LauncherUiState
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    state: LauncherUiState,
    onLaunchFavorite: (FavoriteSlot) -> Unit,
    onOpenDrawer: (focusSearch: Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOrganize: () -> Unit,
    onTriggerGesture: (GestureTrigger) -> Unit,
    onDismissHonorGuide: () -> Unit
) {
    val prefs = state.preferences
    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 78.dp.toPx() }

    // Pure white full-bleed surface with safe-drawing insets for Honor X7d punch-hole & nav bar
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .pointerInput(prefs.layoutMode, listState, gridState) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDx = 0f
                    var totalDy = 0f
                    var triggered = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break

                        val delta = change.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y

                        if (!triggered) {
                            val absX = abs(totalDx)
                            val absY = abs(totalDy)

                            if (absX > swipeThresholdPx && absX > absY * 1.35f) {
                                triggered = true
                                if (totalDx < 0f) {
                                    onTriggerGesture(GestureTrigger.SWIPE_LEFT)
                                } else {
                                    onTriggerGesture(GestureTrigger.SWIPE_RIGHT)
                                }
                            } else if (absY > swipeThresholdPx * 1.15f && absY > absX * 1.45f) {
                                val canScrollDown = when (prefs.layoutMode) {
                                    HomeLayoutMode.MINIMAL_LIST -> listState.canScrollForward
                                    HomeLayoutMode.GRID_3D -> gridState.canScrollForward
                                }
                                val canScrollUp = when (prefs.layoutMode) {
                                    HomeLayoutMode.MINIMAL_LIST -> listState.canScrollBackward
                                    HomeLayoutMode.GRID_3D -> gridState.canScrollBackward
                                }
                                if (totalDy < 0f && !canScrollDown) {
                                    triggered = true
                                    onTriggerGesture(GestureTrigger.SWIPE_UP)
                                } else if (totalDy > 0f && !canScrollUp) {
                                    triggered = true
                                    onTriggerGesture(GestureTrigger.SWIPE_DOWN)
                                }
                            }
                        }
                    }
                }
            }
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onDoubleClick = { onTriggerGesture(GestureTrigger.DOUBLE_TAP) },
                onLongClick = { onTriggerGesture(GestureTrigger.LONG_PRESS) }
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            // Top Minimal Telemetry & Settings Bar
            HomeTopBar(
                dateText = state.currentDateText,
                batteryPercent = state.batteryPercent,
                isCharging = state.isCharging,
                showBattery = prefs.showBatteryPercent,
                isTorchOn = state.isTorchOn,
                onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Hero Swiss Clock
            Text(
                text = state.currentTimeText.ifEmpty { "00:00" },
                style = MaterialTheme.typography.displayLarge,
                color = ObsidianBlack,
                modifier = Modifier
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onTriggerGesture(GestureTrigger.DOUBLE_TAP) },
                        onDoubleClick = { onTriggerGesture(GestureTrigger.DOUBLE_TAP) },
                        onLongClick = { onTriggerGesture(GestureTrigger.LONG_PRESS) }
                    )
                    .testTag("home_clock_text")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Desliza ↑ apps · Doble toque linterna",
                style = MaterialTheme.typography.labelSmall,
                color = MutedInk
            )

            // Optional one-time dismissible Honor X7d setup banner
            AnimatedVisibility(visible = !state.isDefaultHome && !prefs.honorGuideDismissed) {
                HonorSetupPill(
                    onClickSetup = onOpenSettings,
                    onDismiss = onDismissHonorGuide,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Quick Access Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ACCESO RÁPIDO",
                    style = MaterialTheme.typography.labelMedium,
                    color = SecondaryInk,
                    letterSpacing = 1.4.sp
                )

                Surface(
                    onClick = onOpenOrganize,
                    shape = RoundedCornerShape(50),
                    color = PureWhite,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("home_organize_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Organizar acceso rápido",
                            tint = ObsidianBlack,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Organizar",
                            style = MaterialTheme.typography.labelMedium,
                            color = ObsidianBlack
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Distraction-Free Favorites Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (prefs.favorites.isEmpty()) {
                    EmptyFavoritesState(onOrganize = onOpenOrganize)
                } else {
                    when (prefs.layoutMode) {
                        HomeLayoutMode.MINIMAL_LIST -> FavoritesMinimalList(
                            favorites = prefs.favorites,
                            state = state,
                            listState = listState,
                            onLaunchFavorite = onLaunchFavorite
                        )
                        HomeLayoutMode.GRID_3D -> FavoritesGrid3D(
                            favorites = prefs.favorites,
                            state = state,
                            gridState = gridState,
                            showLabels = prefs.showGridLabels,
                            onLaunchFavorite = onLaunchFavorite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Minimal Search & App Drawer Dock
            HomeBottomDock(
                visibleAppsCount = state.visibleApps.size,
                icon3DStyle = prefs.icon3DStyle,
                onOpenSearch = { onOpenDrawer(true) },
                onOpenDrawer = { onOpenDrawer(false) }
            )
        }
    }
}

@Composable
private fun HomeTopBar(
    dateText: String,
    batteryPercent: Int,
    isCharging: Boolean,
    showBattery: Boolean,
    isTorchOn: Boolean,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = dateText.ifEmpty { "HOY" },
            style = MaterialTheme.typography.labelMedium,
            color = SecondaryInk,
            letterSpacing = 1.sp
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isTorchOn) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite,
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.4.dp, PureBlack)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlashlightOn,
                            contentDescription = "Linterna activa",
                            tint = PureBlack,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "ON",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = PureBlack
                        )
                    }
                }
            }

            if (showBattery) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite,
                    shadowElevation = 1.dp,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = "Batería",
                            tint = PureBlack,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$batteryPercent%",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianBlack
                        )
                    }
                }
            }

            Surface(
                onClick = onOpenSettings,
                shape = RoundedCornerShape(14.dp),
                color = PureWhite,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_settings_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Black3DIcon(
                        size = 40.dp,
                        style = Icon3DStyle.KEYCAP_3D,
                        vectorIcon = Icons.Rounded.Settings,
                        contentDescription = "Configuración del launcher"
                    )
                }
            }
        }
    }
}

@Composable
private fun HonorSetupPill(
    onClickSetup: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClickSetup,
        modifier = modifier
            .fillMaxWidth()
            .testTag("honor_setup_banner"),
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Activar en Honor X7d",
                    style = MaterialTheme.typography.titleMedium,
                    color = ObsidianBlack
                )
                Text(
                    text = "Toca para fijar como pantalla de inicio predeterminada",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SecondaryInk
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Ocultar aviso",
                    tint = MutedInk,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FavoritesMinimalList(
    favorites: List<FavoriteSlot>,
    state: LauncherUiState,
    listState: LazyListState,
    onLaunchFavorite: (FavoriteSlot) -> Unit
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(favorites, key = { it.id }) { slot ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val isTorchSlot = slot.functionType == QuickFunctionType.TORCH
            val isHighlighted = isTorchSlot && state.isTorchOn
            val appBitmap = if (slot.kind == FavoriteKind.APP && slot.packageName != null) {
                state.appsByPackage[slot.packageName]?.iconBitmap
            } else {
                null
            }
            val vectorIcon = slot.functionType?.toVectorIcon(isTorchOn = state.isTorchOn)
                ?: if (appBitmap == null) Icons.Rounded.Apps else null

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onLaunchFavorite(slot) }
                    )
                    .testTag("favorite_item_${slot.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Black3DIcon(
                        size = 48.dp,
                        style = state.preferences.icon3DStyle,
                        vectorIcon = vectorIcon,
                        appBitmap = appBitmap,
                        contentDescription = slot.label,
                        isPressed = isPressed,
                        isActiveHighlight = isHighlighted
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = slot.label,
                            style = MaterialTheme.typography.titleLarge,
                            color = ObsidianBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sub = when {
                            isTorchSlot && state.isTorchOn -> "Activa ahora · Toca para apagar"
                            slot.subtitle.isNotBlank() -> slot.subtitle
                            else -> "Acceso rápido"
                        }
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isHighlighted) ObsidianBlack else MutedInk,
                            fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MutedInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
                HorizontalDivider(
                    color = HairlineBorder.copy(alpha = 0.7f),
                    thickness = 0.7.dp,
                    modifier = Modifier.padding(start = 68.dp)
                )
            }
        }
    }
}

@Composable
private fun FavoritesGrid3D(
    favorites: List<FavoriteSlot>,
    state: LauncherUiState,
    gridState: LazyGridState,
    showLabels: Boolean,
    onLaunchFavorite: (FavoriteSlot) -> Unit
) {
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items(favorites, key = { it.id }) { slot ->
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val isTorchSlot = slot.functionType == QuickFunctionType.TORCH
            val isHighlighted = isTorchSlot && state.isTorchOn
            val appBitmap = if (slot.kind == FavoriteKind.APP && slot.packageName != null) {
                state.appsByPackage[slot.packageName]?.iconBitmap
            } else {
                null
            }
            val vectorIcon = slot.functionType?.toVectorIcon(isTorchOn = state.isTorchOn)
                ?: if (appBitmap == null) Icons.Rounded.Apps else null

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onLaunchFavorite(slot) }
                    )
                    .padding(vertical = 6.dp, horizontal = 4.dp)
                    .testTag("favorite_item_${slot.id}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Black3DIcon(
                    size = 64.dp,
                    style = state.preferences.icon3DStyle,
                    vectorIcon = vectorIcon,
                    appBitmap = appBitmap,
                    contentDescription = slot.label,
                    isPressed = isPressed,
                    isActiveHighlight = isHighlighted
                )
                if (showLabels) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = slot.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = ObsidianBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFavoritesState(onOrganize: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Black3DIcon(
            size = 64.dp,
            style = Icon3DStyle.KEYCAP_3D,
            vectorIcon = Icons.Rounded.Tune,
            contentDescription = null
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Sin accesos rápidos fijados",
            style = MaterialTheme.typography.titleLarge,
            color = ObsidianBlack,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Elige tus funciones esenciales para abrirlas sin distracciones.",
            style = MaterialTheme.typography.bodyMedium,
            color = SecondaryInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        Surface(
            onClick = onOrganize,
            shape = RoundedCornerShape(14.dp),
            color = PureWhite,
            shadowElevation = 2.dp,
            border = BorderStroke(1.5.dp, PureBlack)
        ) {
            Text(
                text = "Organizar acceso rápido",
                style = MaterialTheme.typography.titleMedium,
                color = PureBlack,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun HomeBottomDock(
    visibleAppsCount: Int,
    icon3DStyle: Icon3DStyle,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            onClick = onOpenSearch,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("home_search_button"),
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Buscar aplicaciones",
                    tint = PureBlack,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Buscar aplicaciones...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedInk,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Text(
                        text = "$visibleAppsCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianBlack,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Surface(
            onClick = onOpenDrawer,
            shape = RoundedCornerShape(18.dp),
            color = PureWhite,
            modifier = Modifier
                .size(52.dp)
                .testTag("home_drawer_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Black3DIcon(
                    size = 48.dp,
                    style = icon3DStyle,
                    vectorIcon = Icons.Rounded.Apps,
                    contentDescription = "Abrir todas las aplicaciones"
                )
            }
        }
    }
}
