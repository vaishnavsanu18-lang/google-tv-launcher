package com.lumina.tvlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.lumina.tvlauncher.data.AppInfo
import com.lumina.tvlauncher.data.LauncherSettings
import com.lumina.tvlauncher.ui.theme.LauncherBackdropTheme
import com.lumina.tvlauncher.ui.theme.LauncherThemes

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun AppActionsDialog(
    app: AppInfo,
    isPinned: Boolean,
    pinnedIndex: Int,
    pinnedCount: Int,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onMovePinned: (Int) -> Unit,
    onHide: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(app.packageName) {
        initialFocus.requestFocus()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .width(460.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF0F172A))
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.55f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                DialogActionRow(
                    icon = Icons.Rounded.OpenInNew,
                    title = "Open ${app.label}",
                    modifier = Modifier.focusRequester(initialFocus),
                    onClick = {
                        onDismiss()
                        onOpen()
                    }
                )

                DialogActionRow(
                    icon = Icons.Rounded.PushPin,
                    title = if (isPinned) "Unpin from Favorites" else "Pin to Favorites",
                    onClick = {
                        onTogglePin()
                        onDismiss()
                    }
                )

                if (isPinned && pinnedCount > 1) {
                    if (pinnedIndex > 0) {
                        DialogActionRow(
                            icon = Icons.Rounded.ArrowBack,
                            title = "Move Left in Favorites",
                            onClick = { onMovePinned(-1) }
                        )
                    }
                    if (pinnedIndex < pinnedCount - 1) {
                        DialogActionRow(
                            icon = Icons.Rounded.ArrowForward,
                            title = "Move Right in Favorites",
                            onClick = { onMovePinned(1) }
                        )
                    }
                }

                DialogActionRow(
                    icon = Icons.Rounded.VisibilityOff,
                    title = "Hide from Launcher",
                    onClick = onHide
                )

                DialogActionRow(
                    icon = Icons.Rounded.Info,
                    title = "App Info",
                    onClick = {
                        onDismiss()
                        onAppInfo()
                    }
                )

                DialogActionRow(
                    icon = Icons.Rounded.Delete,
                    title = "Uninstall",
                    tint = Color(0xFFFCA5A5),
                    onClick = {
                        onDismiss()
                        onUninstall()
                    }
                )

                DialogActionRow(
                    icon = Icons.Rounded.Close,
                    title = "Cancel",
                    onClick = onDismiss
                )
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SettingsDialog(
    settings: LauncherSettings,
    hiddenApps: List<AppInfo>,
    onDismiss: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onToggleShowMobileApps: (Boolean) -> Unit,
    onUnhideApp: (String) -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        initialFocus.requestFocus()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .width(620.dp)
                .heightIn(max = 560.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF0F172A))
                .padding(28.dp)
        ) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Launcher Settings",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Customize backdrop, layout, and hidden apps",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Backdrop Theme",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(LauncherThemes.all, key = { it.id }) { theme ->
                            val isSelected = theme.id == settings.themeId
                            ThemeOptionCard(
                                theme = theme,
                                isSelected = isSelected,
                                modifier = if (theme.id == LauncherThemes.all.first().id) {
                                    Modifier.focusRequester(initialFocus)
                                } else {
                                    Modifier
                                },
                                onClick = { onSelectTheme(theme.id) }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    DialogActionRow(
                        icon = Icons.Rounded.Schedule,
                        title = "24-Hour Clock",
                        trailingText = if (settings.use24HourClock) "ON" else "OFF",
                        onClick = { onToggle24HourClock(!settings.use24HourClock) }
                    )
                }

                item {
                    DialogActionRow(
                        icon = Icons.Rounded.Smartphone,
                        title = "Show Sideloaded Mobile Apps",
                        trailingText = if (settings.showMobileApps) "ON" else "OFF",
                        onClick = { onToggleShowMobileApps(!settings.showMobileApps) }
                    )
                }

                item {
                    DialogActionRow(
                        icon = Icons.Rounded.Settings,
                        title = "Open Android TV System Settings",
                        onClick = {
                            onDismiss()
                            onOpenSystemSettings()
                        }
                    )
                }

                if (hiddenApps.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Hidden Apps (Select to Unhide)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    items(hiddenApps, key = { it.packageName }) { hiddenApp ->
                        DialogActionRow(
                            icon = Icons.Rounded.Visibility,
                            title = hiddenApp.label,
                            trailingText = "UNHIDE",
                            onClick = { onUnhideApp(hiddenApp.packageName) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    DialogActionRow(
                        icon = Icons.Rounded.Close,
                        title = "Done",
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ThemeOptionCard(
    theme: LauncherBackdropTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.width(140.dp),
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(14.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
        border = ClickableSurfaceDefaults.border(
            border = if (isSelected) {
                Border(BorderStroke(2.dp, theme.accentColor))
            } else {
                Border(BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)))
            },
            focusedBorder = Border(BorderStroke(2.5.dp, Color.White))
        ),
        color = ClickableSurfaceDefaults.color(
            containerColor = Color(0xFF1E293B),
            focusedContainerColor = Color(0xFF283548)
        )
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(theme.topColor, theme.middleColor, theme.bottomColor)
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(theme.accentColor)
                )
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = theme.name,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun DialogActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    tint: Color = Color.White
) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(12.dp)),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.02f),
        border = ClickableSurfaceDefaults.border(
            focusedBorder = Border(BorderStroke(2.dp, accent))
        ),
        color = ClickableSurfaceDefaults.color(
            containerColor = Color(0xFF1E293B).copy(alpha = 0.7f),
            focusedContainerColor = accent.copy(alpha = 0.22f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = tint
                )
            }
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
