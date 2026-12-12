package com.lumina.tvlauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.tvlauncher.ui.HomeScreen
import com.lumina.tvlauncher.ui.LauncherViewModel
import com.lumina.tvlauncher.ui.theme.LauncherThemes
import com.lumina.tvlauncher.ui.theme.LuminaTvTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val backdropTheme = LauncherThemes.byId(uiState.settings.themeId)

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        viewModel.refreshApps()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)

                val packageReceiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        viewModel.refreshApps()
                    }
                }
                val packageFilter = IntentFilter().apply {
                    addAction(Intent.ACTION_PACKAGE_ADDED)
                    addAction(Intent.ACTION_PACKAGE_REMOVED)
                    addAction(Intent.ACTION_PACKAGE_CHANGED)
                    addAction(Intent.ACTION_PACKAGE_REPLACED)
                    addDataScheme("package")
                }
                ContextCompat.registerReceiver(
                    this@MainActivity,
                    packageReceiver,
                    packageFilter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )

                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    unregisterReceiver(packageReceiver)
                }
            }

            LuminaTvTheme(backdropTheme = backdropTheme) {
                HomeScreen(
                    uiState = uiState,
                    backdropTheme = backdropTheme,
                    onLaunchApp = viewModel::launchApp,
                    onOpenAppActions = viewModel::openAppActions,
                    onDismissAppActions = viewModel::closeAppActions,
                    onTogglePin = viewModel::togglePin,
                    onMovePinned = viewModel::movePinned,
                    onSetAppHidden = viewModel::setAppHidden,
                    onOpenAppInfo = viewModel::openAppInfo,
                    onUninstallApp = viewModel::uninstallApp,
                    onSelectFilter = viewModel::setFilter,
                    onToggleSearch = viewModel::toggleSearch,
                    onCloseSearch = viewModel::closeSearch,
                    onUpdateSearchQuery = viewModel::updateSearchQuery,
                    onOpenSettingsDialog = viewModel::openSettingsDialog,
                    onDismissSettingsDialog = viewModel::closeSettingsDialog,
                    onSelectTheme = viewModel::setTheme,
                    onToggle24HourClock = viewModel::setUse24HourClock,
                    onToggleShowMobileApps = viewModel::setShowMobileApps,
                    onOpenSystemSettings = viewModel::openSystemSettings,
                    onOpenWifiSettings = viewModel::openWifiSettings
                )
            }
        }
    }
}
