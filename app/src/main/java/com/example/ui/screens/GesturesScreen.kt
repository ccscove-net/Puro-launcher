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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GestureAction
import com.example.data.GestureBinding
import com.example.data.GestureTrigger
import com.example.ui.components.Black3DIcon
import com.example.ui.components.toVectorIcon
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryInk
import com.example.ui.theme.SoftWhiteSurface
import com.example.ui.viewmodel.LauncherUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GesturesScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onUpdateGesture: (GestureTrigger, GestureAction, String?, String?) -> Unit,
    onResetDefaults: () -> Unit
) {
    BackHandler(onBack = onBack)

    var editingTrigger by remember { mutableStateOf<GestureTrigger?>(null) }
    var pickingAppForTrigger by remember { mutableStateOf<GestureTrigger?>(null) }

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
                        .testTag("gestures_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = ObsidianBlack
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gestos personalizables",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ObsidianBlack
                    )
                    Text(
                        text = "Atajos instantáneos sin consumo en segundo plano",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedInk
                    )
                }
                IconButton(
                    onClick = onResetDefaults,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = "Restablecer gestos",
                        tint = ObsidianBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(GestureTrigger.entries, key = { it.key }) { trigger ->
                    val binding = state.preferences.gestures[trigger]
                        ?: GestureBinding(trigger, GestureAction.NONE)
                    val actionLabel = if (binding.action == GestureAction.LAUNCH_APP &&
                        !binding.targetAppLabel.isNullOrBlank()
                    ) {
                        "Abrir ${binding.targetAppLabel}"
                    } else {
                        binding.action.title
                    }

                    Surface(
                        onClick = { editingTrigger = trigger },
                        shape = RoundedCornerShape(18.dp),
                        color = SoftWhiteSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gesture_row_${trigger.key}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Black3DIcon(
                                size = 46.dp,
                                style = state.preferences.icon3DStyle,
                                vectorIcon = trigger.toVectorIcon(),
                                contentDescription = trigger.title
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = trigger.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ObsidianBlack
                                )
                                Text(
                                    text = actionLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SecondaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MutedInk
                            )
                        }
                    }
                }
            }
        }
    }

    // Gesture Action Selection Bottom Sheet
    val activeTrigger = editingTrigger
    if (activeTrigger != null) {
        val currentBinding = state.preferences.gestures[activeTrigger]
        ModalBottomSheet(
            onDismissRequest = { editingTrigger = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PureWhite,
            contentColor = ObsidianBlack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 6.dp)
            ) {
                Text(
                    text = activeTrigger.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = ObsidianBlack
                )
                Text(
                    text = activeTrigger.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(GestureAction.entries, key = { it.key }) { action ->
                        val isSelected = currentBinding?.action == action
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (action == GestureAction.LAUNCH_APP) {
                                        editingTrigger = null
                                        pickingAppForTrigger = activeTrigger
                                    } else {
                                        onUpdateGesture(activeTrigger, action, null, null)
                                        editingTrigger = null
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Black3DIcon(
                                size = 34.dp,
                                style = state.preferences.icon3DStyle,
                                vectorIcon = action.toVectorIcon(state.isTorchOn),
                                contentDescription = action.title,
                                isActiveHighlight = isSelected
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = action.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = ObsidianBlack,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Seleccionado",
                                    tint = ObsidianBlack
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Specific App Picker Sheet for LAUNCH_APP gesture
    val appTrigger = pickingAppForTrigger
    if (appTrigger != null) {
        ModalBottomSheet(
            onDismissRequest = { pickingAppForTrigger = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PureWhite,
            contentColor = ObsidianBlack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Elegir app para ${appTrigger.title}",
                    style = MaterialTheme.typography.titleLarge,
                    color = ObsidianBlack
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = HairlineBorder)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(state.allApps, key = { "gesture_app_${it.packageName}" }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onUpdateGesture(
                                        appTrigger,
                                        GestureAction.LAUNCH_APP,
                                        app.packageName,
                                        app.label
                                    )
                                    pickingAppForTrigger = null
                                }
                                .padding(horizontal = 6.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Black3DIcon(
                                size = 38.dp,
                                style = state.preferences.icon3DStyle,
                                vectorIcon = if (app.iconBitmap == null) Icons.Rounded.Apps else null,
                                appBitmap = app.iconBitmap,
                                contentDescription = app.label
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = ObsidianBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
