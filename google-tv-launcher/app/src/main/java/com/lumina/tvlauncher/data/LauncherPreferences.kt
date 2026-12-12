package com.lumina.tvlauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lumina.tvlauncher.ui.theme.LauncherThemes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lumina_tv_launcher_prefs"
)

data class LauncherSettings(
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val themeId: String = LauncherThemes.MidnightAurora.id,
    val use24HourClock: Boolean = false,
    val showMobileApps: Boolean = true
)

class LauncherPreferences(private val context: Context) {

    private object Keys {
        val PINNED_PACKAGES_ORDER = stringPreferencesKey("pinned_packages_order")
        val HIDDEN_PACKAGES = stringSetPreferencesKey("hidden_packages")
        val THEME_ID = stringPreferencesKey("theme_id")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val SHOW_MOBILE_APPS = booleanPreferencesKey("show_mobile_apps")
    }

    val settings: Flow<LauncherSettings> = context.launcherDataStore.data.map { prefs ->
        val pinnedRaw = prefs[Keys.PINNED_PACKAGES_ORDER].orEmpty()
        val pinnedList = if (pinnedRaw.isBlank()) {
            emptyList()
        } else {
            pinnedRaw.split("|").filter { it.isNotBlank() }
        }

        LauncherSettings(
            pinnedPackages = pinnedList,
            hiddenPackages = prefs[Keys.HIDDEN_PACKAGES] ?: emptySet(),
            themeId = prefs[Keys.THEME_ID] ?: LauncherThemes.MidnightAurora.id,
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false,
            showMobileApps = prefs[Keys.SHOW_MOBILE_APPS] ?: true
        )
    }

    suspend fun togglePinned(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val current = parsePinned(prefs[Keys.PINNED_PACKAGES_ORDER]).toMutableList()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.PINNED_PACKAGES_ORDER] = current.joinToString("|")
        }
    }

    suspend fun movePinned(packageName: String, delta: Int) {
        context.launcherDataStore.edit { prefs ->
            val current = parsePinned(prefs[Keys.PINNED_PACKAGES_ORDER]).toMutableList()
            val index = current.indexOf(packageName)
            if (index == -1) return@edit
            val targetIndex = (index + delta).coerceIn(0, current.lastIndex)
            if (targetIndex != index) {
                current.removeAt(index)
                current.add(targetIndex, packageName)
                prefs[Keys.PINNED_PACKAGES_ORDER] = current.joinToString("|")
            }
        }
    }

    suspend fun setHidden(packageName: String, hidden: Boolean) {
        context.launcherDataStore.edit { prefs ->
            val currentHidden = (prefs[Keys.HIDDEN_PACKAGES] ?: emptySet()).toMutableSet()
            if (hidden) {
                currentHidden.add(packageName)
                // Remove from pinned list when hiding
                val currentPinned = parsePinned(prefs[Keys.PINNED_PACKAGES_ORDER])
                    .filterNot { it == packageName }
                prefs[Keys.PINNED_PACKAGES_ORDER] = currentPinned.joinToString("|")
            } else {
                currentHidden.remove(packageName)
            }
            prefs[Keys.HIDDEN_PACKAGES] = currentHidden
        }
    }

    suspend fun setTheme(themeId: String) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.THEME_ID] = themeId
        }
    }

    suspend fun setUse24HourClock(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.USE_24_HOUR_CLOCK] = enabled
        }
    }

    suspend fun setShowMobileApps(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_MOBILE_APPS] = enabled
        }
    }

    private fun parsePinned(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").filter { it.isNotBlank() }
    }
}
