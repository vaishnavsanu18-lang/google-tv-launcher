package com.lumina.tvlauncher.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.tvlauncher.data.AppFilter
import com.lumina.tvlauncher.data.AppInfo
import com.lumina.tvlauncher.data.AppRepository
import com.lumina.tvlauncher.data.LauncherPreferences
import com.lumina.tvlauncher.data.LauncherSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
    val isLoading: Boolean = true,
    val settings: LauncherSettings = LauncherSettings(),
    val pinnedApps: List<AppInfo> = emptyList(),
    val visibleApps: List<AppInfo> = emptyList(),
    val hiddenApps: List<AppInfo> = emptyList(),
    val selectedFilter: AppFilter = AppFilter.ALL,
    val searchQuery: String = "",
    val showSearch: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val selectedAppForActions: AppInfo? = null
)

private data class LauncherInternalState(
    val allApps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
    val selectedFilter: AppFilter = AppFilter.ALL,
    val searchQuery: String = "",
    val showSearch: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val selectedPackageForActions: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    private val preferences = LauncherPreferences(application)

    private val internalState = MutableStateFlow(LauncherInternalState())

    val uiState: StateFlow<LauncherUiState> = combine(
        preferences.settings,
        internalState
    ) { settings, internal ->
        val appsByPackage = internal.allApps.associateBy { it.packageName }
        val hiddenSet = settings.hiddenPackages

        val pinnedApps = settings.pinnedPackages
            .filterNot { it in hiddenSet }
            .mapNotNull { appsByPackage[it] }

        val hiddenApps = internal.allApps.filter { it.packageName in hiddenSet }

        val query = internal.searchQuery.trim().lowercase()
        val effectiveFilter = if (settings.showMobileApps) internal.selectedFilter else AppFilter.TV_ONLY

        val visibleApps = internal.allApps.filter { app ->
            if (app.packageName in hiddenSet) return@filter false
            val matchesFilter = when (effectiveFilter) {
                AppFilter.ALL -> true
                AppFilter.TV_ONLY -> app.isTvApp
                AppFilter.MOBILE_ONLY -> !app.isTvApp
            }
            val matchesQuery = query.isEmpty() || app.label.lowercase().contains(query)
            matchesFilter && matchesQuery
        }

        val selectedApp = internal.selectedPackageForActions?.let { appsByPackage[it] }

        LauncherUiState(
            isLoading = internal.isLoading,
            settings = settings,
            pinnedApps = pinnedApps,
            visibleApps = visibleApps,
            hiddenApps = hiddenApps,
            selectedFilter = effectiveFilter,
            searchQuery = internal.searchQuery,
            showSearch = internal.showSearch,
            showSettingsDialog = internal.showSettingsDialog,
            selectedAppForActions = selectedApp
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    init {
        viewModelScope.launch {
            preferences.settings
                .map { it.showMobileApps }
                .distinctUntilChanged()
                .collect { includeMobile ->
                    loadApps(includeMobile)
                }
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            loadApps(uiState.value.settings.showMobileApps)
        }
    }

    private suspend fun loadApps(includeMobileApps: Boolean) {
        val loaded = repository.loadInstalledApps(includeMobileApps)
        internalState.value = internalState.value.copy(
            allApps = loaded,
            isLoading = false
        )
    }

    fun setFilter(filter: AppFilter) {
        internalState.value = internalState.value.copy(selectedFilter = filter)
    }

    fun toggleSearch() {
        val next = !internalState.value.showSearch
        internalState.value = internalState.value.copy(
            showSearch = next,
            searchQuery = if (next) internalState.value.searchQuery else ""
        )
    }

    fun closeSearch() {
        internalState.value = internalState.value.copy(showSearch = false, searchQuery = "")
    }

    fun updateSearchQuery(query: String) {
        internalState.value = internalState.value.copy(searchQuery = query)
    }

    fun openSettingsDialog() {
        internalState.value = internalState.value.copy(showSettingsDialog = true)
    }

    fun closeSettingsDialog() {
        internalState.value = internalState.value.copy(showSettingsDialog = false)
    }

    fun openAppActions(app: AppInfo) {
        internalState.value = internalState.value.copy(selectedPackageForActions = app.packageName)
    }

    fun closeAppActions() {
        internalState.value = internalState.value.copy(selectedPackageForActions = null)
    }

    fun togglePin(packageName: String) {
        viewModelScope.launch { preferences.togglePinned(packageName) }
    }

    fun movePinned(packageName: String, delta: Int) {
        viewModelScope.launch { preferences.movePinned(packageName, delta) }
    }

    fun setAppHidden(packageName: String, hidden: Boolean) {
        viewModelScope.launch { preferences.setHidden(packageName, hidden) }
        if (hidden && internalState.value.selectedPackageForActions == packageName) {
            closeAppActions()
        }
    }

    fun setTheme(themeId: String) {
        viewModelScope.launch { preferences.setTheme(themeId) }
    }

    fun setUse24HourClock(enabled: Boolean) {
        viewModelScope.launch { preferences.setUse24HourClock(enabled) }
    }

    fun setShowMobileApps(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowMobileApps(enabled) }
    }

    fun launchApp(app: AppInfo) {
        val intent = app.launchIntent?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivitySafely(intent, "Unable to launch ${app.label}")
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivitySafely(intent, "Unable to open app info")
    }

    fun uninstallApp(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivitySafely(intent, "Unable to open uninstall prompt")
    }

    fun openSystemSettings() {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivitySafely(intent, "Unable to open system settings")
    }

    fun openWifiSettings() {
        val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivitySafely(intent, "Unable to open network settings")
    }

    private fun startActivitySafely(intent: Intent?, errorMessage: String) {
        val appContext = getApplication<Application>()
        if (intent == null) {
            Toast.makeText(appContext, errorMessage, Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            appContext.startActivity(intent)
        }.onFailure {
            Toast.makeText(appContext, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }
}
