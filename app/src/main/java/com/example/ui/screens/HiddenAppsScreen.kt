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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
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
import com.example.data.InstalledApp
import com.example.ui.components.Black3DIcon
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryInk
import com.example.ui.theme.SoftWhiteSurface
import com.example.ui.viewmodel.LauncherUiState

@Composable
fun HiddenAppsScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onSetHidden: (packageName: String, hidden: Boolean) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }

    val filteredAll = remember(state.allApps, query) {
        val q = query.trim()
        if (q.isEmpty()) state.allApps else state.allApps.filter {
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
                        .testTag("hidden_back_button")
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
                        text = "Aplicaciones ocultas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ObsidianBlack
                    )
                    Text(
                        text = "${state.hiddenApps.size} ocultas del cajón principal",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SoftWhiteSurface,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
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
                        tint = ObsidianBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Buscar aplicación para ocultar...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = ObsidianBlack),
                            cursorBrush = SolidColor(ObsidianBlack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hidden_search_input")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (state.hiddenApps.isNotEmpty() && query.isBlank()) {
                    item {
                        Text(
                            text = "OCULTAS ACTUALMENTE (TOCA PARA ABRIR)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SecondaryInk,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    items(state.hiddenApps, key = { "hidden_top_${it.packageName}" }) { app ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SoftWhiteSurface,
                            border = BorderStroke(1.dp, HairlineBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onLaunchApp(app) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Black3DIcon(
                                    size = 42.dp,
                                    style = state.preferences.icon3DStyle,
                                    vectorIcon = if (app.iconBitmap == null) Icons.Rounded.Apps else null,
                                    appBitmap = app.iconBitmap,
                                    contentDescription = app.label
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ObsidianBlack,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Oculta · Toca para abrir",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedInk
                                    )
                                }
                                Surface(
                                    onClick = { onSetHidden(app.packageName, false) },
                                    shape = RoundedCornerShape(50),
                                    color = PureWhite,
                                    shadowElevation = 1.dp,
                                    border = BorderStroke(1.4.dp, ObsidianBlack)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Visibility,
                                            contentDescription = "Mostrar ${app.label}",
                                            tint = ObsidianBlack,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Mostrar",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ObsidianBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(10.dp)) }
                }

                item {
                    Text(
                        text = "TODAS LAS APLICACIONES",
                        style = MaterialTheme.typography.labelMedium,
                        color = SecondaryInk,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(filteredAll, key = { "all_hide_${it.packageName}" }) { app ->
                    val isHidden = app.packageName in state.preferences.hiddenPackages
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSetHidden(app.packageName, !isHidden) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("hidden_toggle_${app.packageName}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Black3DIcon(
                            size = 42.dp,
                            style = state.preferences.icon3DStyle,
                            vectorIcon = if (app.iconBitmap == null) Icons.Rounded.VisibilityOff else null,
                            appBitmap = app.iconBitmap,
                            contentDescription = app.label,
                            isActiveHighlight = isHidden
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = ObsidianBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isHidden) "Oculta del cajón" else "Visible",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedInk
                            )
                        }
                        Switch(
                            checked = isHidden,
                            onCheckedChange = { checked -> onSetHidden(app.packageName, checked) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBlack,
                                checkedTrackColor = PureWhite,
                                checkedBorderColor = ObsidianBlack,
                                uncheckedThumbColor = MutedInk,
                                uncheckedTrackColor = PureWhite,
                                uncheckedBorderColor = HairlineBorder
                            )
                        )
                    }
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.5f), thickness = 0.6.dp)
                }
            }
        }
    }
}
