package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FavoriteKind
import com.example.data.InstalledApp
import com.example.ui.components.Black3DIcon
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedInk
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SecondaryInk
import com.example.ui.theme.SoftWhiteSurface
import com.example.ui.viewmodel.LauncherUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AppDrawerScreen(
    state: LauncherUiState,
    focusSearchOnOpen: Boolean,
    onBack: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onToggleFavoriteApp: (InstalledApp) -> Unit,
    onHideApp: (InstalledApp) -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onOpenHiddenApps: () -> Unit
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var selectedAppForMenu by remember { mutableStateOf<InstalledApp?>(null) }
    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(focusSearchOnOpen) {
        if (focusSearchOnOpen) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val filteredApps = remember(state.visibleApps, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            state.visibleApps
        } else {
            state.visibleApps.filter { it.label.contains(q, ignoreCase = true) }
        }
    }

    val favoritePackages = remember(state.preferences.favorites) {
        state.preferences.favorites
            .filter { it.kind == FavoriteKind.APP && it.packageName != null }
            .mapNotNull { it.packageName }
            .toSet()
    }

    val alphabetIndexMap = remember(filteredApps) {
        val map = LinkedHashMap<Char, Int>()
        filteredApps.forEachIndexed { idx, app ->
            val ch = app.label.firstOrNull()?.uppercaseChar() ?: '#'
            val key = if (ch in 'A'..'Z') ch else '#'
            if (!map.containsKey(key)) {
                map[key] = idx
            }
        }
        map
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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("drawer_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver al inicio",
                        tint = ObsidianBlack
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aplicaciones",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ObsidianBlack
                    )
                    Text(
                        text = "${state.visibleApps.size} visibles",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedInk
                    )
                }

                if (state.hiddenApps.isNotEmpty()) {
                    Surface(
                        onClick = onOpenHiddenApps,
                        shape = RoundedCornerShape(50),
                        color = SoftWhiteSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.testTag("drawer_hidden_link")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = "Aplicaciones ocultas",
                                tint = ObsidianBlack,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${state.hiddenApps.size} ocultas",
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianBlack
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Minimal White Search Input
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SoftWhiteSurface,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = ObsidianBlack,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Filtrar por nombre...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MutedInk
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = ObsidianBlack),
                            cursorBrush = SolidColor(ObsidianBlack),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .testTag("drawer_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Limpiar búsqueda",
                                tint = SecondaryInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // App List + Right A-Z Fast Index Strip
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (filteredApps.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Black3DIcon(
                            size = 56.dp,
                            style = state.preferences.icon3DStyle,
                            vectorIcon = Icons.Rounded.Search,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (state.isLoadingApps) "Cargando aplicaciones..." else "Sin coincidencias",
                            style = MaterialTheme.typography.titleLarge,
                            color = ObsidianBlack
                        )
                    }
                } else {
                    Row(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            items(filteredApps, key = { it.packageName }) { app ->
                                val interactionSource = remember { MutableInteractionSource() }
                                val isPressed by interactionSource.collectIsPressedAsState()
                                val isPinned = app.packageName in favoritePackages

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .combinedClickable(
                                            interactionSource = interactionSource,
                                            indication = null,
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = { selectedAppForMenu = app }
                                        )
                                        .testTag("drawer_app_${app.packageName}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Black3DIcon(
                                            size = 44.dp,
                                            style = state.preferences.icon3DStyle,
                                            vectorIcon = if (app.iconBitmap == null) Icons.Rounded.Apps else null,
                                            appBitmap = app.iconBitmap,
                                            contentDescription = app.label,
                                            isPressed = isPressed,
                                            isActiveHighlight = isPinned
                                        )
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.label,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontSize = 16.sp,
                                                color = ObsidianBlack,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (isPinned) {
                                                Text(
                                                    text = "En acceso rápido",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SecondaryInk
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { selectedAppForMenu = app },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("drawer_options_${app.packageName}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MoreVert,
                                                contentDescription = "Opciones para ${app.label}",
                                                tint = ObsidianBlack,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    HorizontalDivider(
                                        color = HairlineBorder.copy(alpha = 0.5f),
                                        thickness = 0.6.dp,
                                        modifier = Modifier.padding(start = 62.dp)
                                    )
                                }
                            }
                        }

                        // Alphabetical Quick-Jump Rail
                        if (alphabetIndexMap.size > 3 && searchQuery.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(26.dp)
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.SpaceEvenly,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                alphabetIndexMap.forEach { (letter, index) ->
                                    Text(
                                        text = letter.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SecondaryInk,
                                        modifier = Modifier
                                            .clickable {
                                                coroutineScope.launch {
                                                    listState.scrollToItem(index)
                                                }
                                            }
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Pure White App Actions Bottom Sheet
    val menuApp = selectedAppForMenu
    if (menuApp != null) {
        val isPinned = menuApp.packageName in favoritePackages
        ModalBottomSheet(
            onDismissRequest = { selectedAppForMenu = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PureWhite,
            contentColor = ObsidianBlack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Black3DIcon(
                        size = 50.dp,
                        style = state.preferences.icon3DStyle,
                        vectorIcon = if (menuApp.iconBitmap == null) Icons.Rounded.Apps else null,
                        appBitmap = menuApp.iconBitmap,
                        contentDescription = menuApp.label
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = menuApp.label,
                            style = MaterialTheme.typography.titleLarge,
                            color = ObsidianBlack
                        )
                        Text(
                            text = menuApp.packageName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                DrawerMenuActionRow(
                    icon = Icons.Rounded.OpenInNew,
                    label = "Abrir aplicación",
                    onClick = {
                        selectedAppForMenu = null
                        onLaunchApp(menuApp)
                    }
                )
                DrawerMenuActionRow(
                    icon = if (isPinned) Icons.Rounded.BookmarkRemove else Icons.Rounded.BookmarkAdd,
                    label = if (isPinned) "Quitar de acceso rápido" else "Fijar en acceso rápido",
                    onClick = {
                        selectedAppForMenu = null
                        onToggleFavoriteApp(menuApp)
                    }
                )
                DrawerMenuActionRow(
                    icon = Icons.Rounded.VisibilityOff,
                    label = "Ocultar aplicación",
                    onClick = {
                        selectedAppForMenu = null
                        onHideApp(menuApp)
                    }
                )
                DrawerMenuActionRow(
                    icon = Icons.Rounded.Info,
                    label = "Información de la aplicación",
                    onClick = {
                        selectedAppForMenu = null
                        onOpenAppInfo(menuApp)
                    }
                )
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun DrawerMenuActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ObsidianBlack,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = ObsidianBlack
        )
    }
}
