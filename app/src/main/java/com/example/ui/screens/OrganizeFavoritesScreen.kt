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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FavoriteKind
import com.example.data.InstalledApp
import com.example.data.QuickFunctionType
import com.example.ui.components.Black3DIcon
import com.example.ui.components.toVectorIcon
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryInk
import com.example.ui.theme.SoftWhiteSurface
import com.example.ui.viewmodel.LauncherUiState

@Composable
fun OrganizeFavoritesScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onMoveUp: (String) -> Unit,
    onMoveDown: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onToggleFunction: (QuickFunctionType) -> Unit,
    onToggleApp: (InstalledApp) -> Unit
) {
    BackHandler(onBack = onBack)
    var appQuery by remember { mutableStateOf("") }

    val activeFunctionIds = remember(state.preferences.favorites) {
        state.preferences.favorites.mapNotNull { it.functionType?.id }.toSet()
    }
    val activeAppPackages = remember(state.preferences.favorites) {
        state.preferences.favorites
            .filter { it.kind == FavoriteKind.APP }
            .mapNotNull { it.packageName }
            .toSet()
    }

    val filteredApps = remember(state.visibleApps, appQuery) {
        val q = appQuery.trim()
        if (q.isEmpty()) state.visibleApps else state.visibleApps.filter {
            it.label.contains(q, ignoreCase = true)
        }
    }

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
                        .testTag("organize_back_button")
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
                        text = "Organizar acceso rápido",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ObsidianBlack
                    )
                    Text(
                        text = "${state.preferences.favorites.size} elementos fijados en inicio",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "ORDEN ACTUAL EN PANTALLA PRINCIPAL",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryInk,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                if (state.preferences.favorites.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftWhiteSurface,
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Toca cualquier función o aplicación abajo para añadirla a tu inicio.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryInk,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = state.preferences.favorites,
                        key = { _, item -> "active_${item.id}" }
                    ) { index, slot ->
                        val appBitmap = slot.packageName?.let { state.appsByPackage[it]?.iconBitmap }
                        val vectorIcon = slot.functionType?.toVectorIcon(state.isTorchOn)
                            ?: if (appBitmap == null) Icons.Rounded.Apps else null

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftWhiteSurface,
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Black3DIcon(
                                    size = 40.dp,
                                    style = state.preferences.icon3DStyle,
                                    vectorIcon = vectorIcon,
                                    appBitmap = appBitmap,
                                    contentDescription = slot.label
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = slot.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ObsidianBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onMoveUp(slot.id) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowUp,
                                        contentDescription = "Subir ${slot.label}",
                                        tint = if (index > 0) ObsidianBlack else MutedInk.copy(alpha = 0.4f)
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveDown(slot.id) },
                                    enabled = index < state.preferences.favorites.lastIndex,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Bajar ${slot.label}",
                                        tint = if (index < state.preferences.favorites.lastIndex) {
                                            ObsidianBlack
                                        } else {
                                            MutedInk.copy(alpha = 0.4f)
                                        }
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveFavorite(slot.id) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Quitar ${slot.label}",
                                        tint = SecondaryInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "FUNCIONES ESENCIALES DEL TELÉFONO",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryInk,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(QuickFunctionType.entries, key = { it.id }) { fn ->
                    val isAdded = fn.id in activeFunctionIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleFunction(fn) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("toggle_fn_${fn.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Black3DIcon(
                            size = 42.dp,
                            style = state.preferences.icon3DStyle,
                            vectorIcon = fn.toVectorIcon(state.isTorchOn),
                            contentDescription = fn.label,
                            isActiveHighlight = isAdded
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = fn.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = ObsidianBlack
                            )
                            Text(
                                text = fn.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureWhite,
                            shadowElevation = if (isAdded) 2.dp else 0.dp,
                            border = BorderStroke(
                                width = if (isAdded) 1.5.dp else 1.dp,
                                color = if (isAdded) ObsidianBlack else HairlineBorder
                            )
                        ) {
                            Icon(
                                imageVector = if (isAdded) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = if (isAdded) "Añadida" else "Añadir",
                                tint = ObsidianBlack,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.5f), thickness = 0.6.dp)
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "APLICACIONES INSTALADAS",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryInk,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftWhiteSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = SecondaryInk,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (appQuery.isEmpty()) {
                                    Text(
                                        text = "Buscar app para fijar...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk
                                    )
                                }
                                BasicTextField(
                                    value = appQuery,
                                    onValueChange = { appQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ObsidianBlack),
                                    cursorBrush = SolidColor(ObsidianBlack),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                items(filteredApps, key = { "pick_${it.packageName}" }) { app ->
                    val isAdded = app.packageName in activeAppPackages
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleApp(app) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Black3DIcon(
                            size = 42.dp,
                            style = state.preferences.icon3DStyle,
                            vectorIcon = if (app.iconBitmap == null) Icons.Rounded.Apps else null,
                            appBitmap = app.iconBitmap,
                            contentDescription = app.label,
                            isActiveHighlight = isAdded
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureWhite,
                            shadowElevation = if (isAdded) 2.dp else 0.dp,
                            border = BorderStroke(
                                width = if (isAdded) 1.5.dp else 1.dp,
                                color = if (isAdded) ObsidianBlack else HairlineBorder
                            )
                        ) {
                            Icon(
                                imageVector = if (isAdded) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = if (isAdded) "Fijada" else "Fijar",
                                tint = ObsidianBlack,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.5f), thickness = 0.6.dp)
                }
            }
        }
    }
}
