package com.lumina.tvlauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    suspend fun loadInstalledApps(includeMobileApps: Boolean): List<AppInfo> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val ownPackage = context.packageName
            val appsByPackage = linkedMapOf<String, AppInfo>()

            // 1. Primary TV Leanback apps
            val tvResolveInfos = queryCategory(pm, Intent.CATEGORY_LEANBACK_LAUNCHER)
            for (info in tvResolveInfos) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == ownPackage) continue
                if (!appsByPackage.containsKey(pkg)) {
                    appsByPackage[pkg] = buildAppInfo(pm, info, isTvApp = true)
                }
            }

            // 2. Optional sideloaded mobile apps
            if (includeMobileApps) {
                val mobileResolveInfos = queryCategory(pm, Intent.CATEGORY_LAUNCHER)
                for (info in mobileResolveInfos) {
                    val pkg = info.activityInfo?.packageName ?: continue
                    if (pkg == ownPackage) continue
                    if (!appsByPackage.containsKey(pkg)) {
                        appsByPackage[pkg] = buildAppInfo(pm, info, isTvApp = false)
                    }
                }
            }

            appsByPackage.values.sortedBy { it.label.lowercase() }
        }

    private fun queryCategory(pm: PackageManager, category: String): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        }
    }

    private fun buildAppInfo(
        pm: PackageManager,
        resolveInfo: ResolveInfo,
        isTvApp: Boolean
    ): AppInfo {
        val activityInfo = resolveInfo.activityInfo
        val pkg = activityInfo.packageName
        val label = resolveInfo.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg

        val bannerBitmap = runCatching {
            activityInfo.loadBanner(pm)?.toScaledImageBitmap(width = 320, height = 180)
        }.getOrNull()

        val iconBitmap = runCatching {
            activityInfo.loadIcon(pm)?.toScaledImageBitmap(width = 128, height = 128)
        }.getOrNull()

        val launchIntent = pm.getLeanbackLaunchIntentForPackage(pkg)
            ?: pm.getLaunchIntentForPackage(pkg)

        return AppInfo(
            packageName = pkg,
            label = label,
            banner = bannerBitmap,
            icon = iconBitmap,
            isTvApp = isTvApp,
            launchIntent = launchIntent
        )
    }

    private fun Drawable.toScaledImageBitmap(width: Int, height: Int): ImageBitmap {
        val targetW = intrinsicWidth.takeIf { it in 1..width } ?: width
        val targetH = intrinsicHeight.takeIf { it in 1..height } ?: height
        return toBitmap(width = targetW, height = targetH).asImageBitmap()
    }
}
