package com.lumina.tvlauncher.data

import android.content.Intent
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

@Immutable
data class AppInfo(
    val packageName: String,
    val label: String,
    val banner: ImageBitmap?,
    val icon: ImageBitmap?,
    val isTvApp: Boolean,
    val launchIntent: Intent?
)

enum class AppFilter(val label: String) {
    ALL("All Apps"),
    TV_ONLY("TV Apps"),
    MOBILE_ONLY("Sideloaded")
}
