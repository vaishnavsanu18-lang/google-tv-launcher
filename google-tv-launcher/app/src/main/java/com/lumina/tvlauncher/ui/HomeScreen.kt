package com.lumina.tvlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.lumina.tvlauncher.data.AppFilter
import com.lumina.tvlauncher.data.AppInfo
import com.lumina.tvlauncher.ui.components.AppActionsDialog
import com.lumina.tvlauncher.ui.components.AppTile
import com.lumina.tvlauncher.ui.components.SettingsDialog
import com.lumina.tvlauncher.ui.theme.LauncherBackdropTheme
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    backdropTheme: LauncherBackdropTheme,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenAppActions: (AppInfo) -> Unit,
    onDismissAppActions: () -> Unit,
    onTogglePin: (String) -> Unit,
    onMovePinned: (String, Int) -> Unit,
    onSetAppHidden: (String, Boolean) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onSelectFilter: (AppFilter) -> Unit,
    onToggleSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onUpdateSearchQuery: (String) -> Unit,
    onOpenSettingsDialog: () -> Unit,
    onDismissSettingsDialog: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onToggleShowMobileApps: (Boolean) -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenWifiSettings: () -> Unit
) {
    // Consume Back on the root home screen; dismiss overlays when open.
    BackHandler(enabled = true) {
        when {
            uiState.selectedAppForActions != null -> onDismissAppActions()
            uiState.showSettingsDialog -> onDismissSettingsDialog()
            uiState.showSearch -> onCloseSearch()
        }
    }

    val pinnedSet = remember(uiState.settings.pinnedPackages) {
        uiState.settings.pinnedPackages.toSet()
    }

    val searchFocusRequester = remember { FocusRequester() }
    LaunchedEffect(uiState.showSearch) {
        if (uiState.showSearch) {
            searchFocusRequester.requestFocus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        backdropTheme.topColor,
                        backdropTheme.middleColor,
                        backdropTheme.bottomColor
                    )
                )
            )
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 48.dp, vertical = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Top Status Bar
            item(span = { GridItemSpan(maxLineSpan) }) {
                TopLauncherBar(
                    use24HourClock = uiState.settings.use24HourClock,
                    accentColor = backdropTheme.accentColor,
                    isSearchActive = uiState.showSearch,
                    onToggleSearch = onToggleSearch,
                    onOpenWifi = onOpenWifiSettings,
                    onOpenSystemSettings = onOpenSystemSettings,
                    onOpenLauncherSettings = onOpenSettingsDialog
                )
            }

            // Optional Search Bar
            if (uiState.showSearch) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SearchInputBar(
                        query = uiState.searchQuery,
                        onQueryChange = onUpdateSearchQuery,
                        onClose = onCloseSearch,
                        focusRequester = searchFocusRequester
                    )
                }
            }

            // Favorites Section (hidden when actively filtering by search)
            if (uiState.searchQuery.isBlank()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    FavoritesSection(
                        pinnedApps = uiState.pinnedApps,
                        onLaunchApp = onLaunchApp,
                        onOpenAppActions = onOpenAppActions
                    )
                }
            }

            // All Apps Header & Filter Row
            item(span = { GridItemSpan(maxLineSpan) }) {
                AppsHeaderRow(
                    appCount = uiState.visibleApps.size,
                    showMobileFilters = uiState.settings.showMobileApps,
                    selectedFilter = uiState.selectedFilter,
                    onSelectFilter = onSelectFilter
                )
            }

            // Empty / Loading State
            if (uiState.isLoading) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyStateBanner(message = "Loading installed apps...")
                }
            } else if (uiState.visibleApps.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val message = if (uiState.searchQuery.isNotBlank()) {
                        "No apps match \"${uiState.searchQuery}\""
                    } else {
                        "No apps found in this category"
                    }
                    EmptyStateBanner(message = message)
                }
            } else {
                items(
                    items = uiState.visibleApps,
                    key = { it.packageName }
                ) { app ->
                    AppTile(
                        app = app,
                        isPinned = app.packageName in pinnedSet,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onOpenAppActions(app) }
                    )
                }
            }
        }

        // Long-press App Actions Modal
        uiState.selectedAppForActions?.let { selectedApp ->
            val pinnedIndex = uiState.settings.pinnedPackages.indexOf(selectedApp.packageName)
            AppActionsDialog(
                app = selectedApp,
                isPinned = pinnedIndex >= 0,
                pinnedIndex = pinnedIndex,
                pinnedCount = uiState.settings.pinnedPackages.size,
                onDismiss = onDismissAppActions,
                onOpen = { onLaunchApp(selectedApp) },
                onTogglePin = { onTogglePin(selectedApp.packageName) },
                onMovePinned = { delta -> onMovePinned(selectedApp.packageName, delta) },
                onHide = { onSetAppHidden(selectedApp.packageName, true) },
                onAppInfo = { onOpenAppInfo(selectedApp.packageName) },
                onUninstall = { onUninstallApp(selectedApp.packageName) }
            )
        }

        // Launcher Settings Modal
        if (uiState.showSettingsDialog) {
            SettingsDialog(
                settings = uiState.settings,
                hiddenApps = uiState.hiddenApps,
                onDismiss = onDismissSettingsDialog,
                onSelectTheme = onSelectTheme,
                onToggle24HourClock = onToggle24HourClock,
                onToggleShowMobileApps = onToggleShowMobileApps,
                onUnhideApp = { pkg -> onSetAppHidden(pkg, false) },
                onOpenSystemSettings = onOpenSystemSettings
            )
        }
    }
}

@Composable
private fun TopLauncherBar(
    use24HourClock: Boolean,
    accentColor: Color,
    isSearchActive: Boolean,
    onToggleSearch: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onOpenLauncherSettings: () -> Unit
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(10_000L)
        }
    }

    val timePattern = if (use24HourClock) "HH:mm" else "h:mm a"
    val timeText = remember(now, use24HourClock) {
        now.format(DateTimeFormatter.ofPattern(timePattern, Locale.getDefault()))
    }
    val dateText = remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Brand Badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tv,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = "LUMINA TV",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Long-press Select on an app for options",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.55f)
                )
            }
        }

        // Quick Actions + Clock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HeaderIconButton(
                icon = Icons.Rounded.Search,
                contentDescription = "Search apps",
                isActive = isSearchActive,
                onClick = onToggleSearch
            )
            HeaderIconButton(
                icon = Icons.Rounded.Wifi,
                contentDescription = "Network settings",
                onClick = onOpenWifi
            )
            HeaderIconButton(
                icon = Icons.Rounded.Palette,
                contentDescription = "Launcher settings",
                onClick = onOpenLauncherSettings
            )
            HeaderIconButton(
                icon = Icons.Rounded.Settings,
                contentDescription = "Android system settings",
                onClick = onOpenSystemSettings
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    isActive: Boolean = false
) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        modifier = Modifier.size(44.dp),
        shape = ClickableSurfaceDefaults.shape(shape = CircleShape),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.12f),
        border = ClickableSurfaceDefaults.border(
            border = if (isActive) {
                Border(BorderStroke(1.5.dp, accent))
            } else {
                Border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)))
            },
            focusedBorder = Border(BorderStroke(2.dp, accent))
        ),
        color = ClickableSurfaceDefaults.color(
            containerColor = if (isActive) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
            focusedContainerColor = accent.copy(alpha = 0.30f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun SearchInputBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    focusRequester: FocusRequester
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = "Filter apps by name...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.45f)
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                cursorBrush = SolidColor(accent),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        }
        Surface(
            onClick = onClose,
            shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(8.dp)),
            scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f),
            border = ClickableSurfaceDefaults.border(
                focusedBorder = Border(BorderStroke(2.dp, accent))
            ),
            color = ClickableSurfaceDefaults.color(
                containerColor = Color.White.copy(alpha = 0.1f),
                focusedContainerColor = accent.copy(alpha = 0.25f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close search",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun FavoritesSection(
    pinnedApps: List<AppInfo>,
    onLaunchApp: (AppInfo) -> Unit,
    onOpenAppActions: (AppInfo) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Favorites",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )

        if (pinnedApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = "No pinned apps yet. Hold the Select button on any app below to pin it here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(
                    items = pinnedApps,
                    key = { "pinned_${it.packageName}" }
                ) { app ->
                    AppTile(
                        app = app,
                        isPinned = true,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onOpenAppActions(app) },
                        modifier = Modifier.width(196.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AppsHeaderRow(
    appCount: Int,
    showMobileFilters: Boolean,
    selectedFilter: AppFilter,
    onSelectFilter: (AppFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Apps",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "$appCount",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.55f)
            )
        }

        if (showMobileFilters) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppFilter.entries.forEach { filter ->
                    FilterPill(
                        label = filter.label,
                        isSelected = filter == selectedFilter,
                        onClick = { onSelectFilter(filter) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun FilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(50)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f),
        border = ClickableSurfaceDefaults.border(
            border = if (isSelected) {
                Border(BorderStroke(1.5.dp, accent))
            } else {
                Border(BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)))
            },
            focusedBorder = Border(BorderStroke(2.dp, Color.White))
        ),
        color = ClickableSurfaceDefaults.color(
            containerColor = if (isSelected) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f),
            focusedContainerColor = accent.copy(alpha = 0.35f)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun EmptyStateBanner(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}
