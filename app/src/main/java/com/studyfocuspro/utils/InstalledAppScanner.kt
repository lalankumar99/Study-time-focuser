package com.studyfocuspro.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import com.studyfocuspro.data.entity.MonitoredAppEntity
import com.studyfocuspro.domain.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppScanner(private val context: Context) {

    suspend fun queryLaunchableApps(
        monitoredApps: List<MonitoredAppEntity>
    ): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                mainIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        val studySet = monitoredApps
            .filter { it.category == "STUDY_TOOL" }
            .map { it.packageName }
            .toSet()
        val distractingSet = monitoredApps
            .filter { it.category == "DISTRACTING" }
            .map { it.packageName }
            .toSet()

        val discovered = resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
                val icon = runCatching { info.loadIcon(pm) }.getOrNull()
                val categoryTag = inferCategoryTag(pkg, label)
                InstalledAppInfo(
                    packageName = pkg,
                    appName = label,
                    categoryTag = categoryTag,
                    isSelectedAsStudyApp = studySet.contains(pkg),
                    isSelectedAsDistractingApp = distractingSet.contains(pkg),
                    icon = icon
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }

        // Only append sample presets if the environment has fewer than 3 launchable apps
        val resultList = if (discovered.size >= 3) {
            discovered
        } else {
            val curatedFallbacks = listOf(
                InstalledAppInfo(
                    packageName = "com.google.android.apps.docs",
                    appName = "Google Docs & PDF Reader",
                    categoryTag = "PDF Reader",
                    isSelectedAsStudyApp = studySet.contains("com.google.android.apps.docs"),
                    isSelectedAsDistractingApp = distractingSet.contains("com.google.android.apps.docs")
                ),
                InstalledAppInfo(
                    packageName = "com.google.android.keep",
                    appName = "Keep Study Notes",
                    categoryTag = "Notes Application",
                    isSelectedAsStudyApp = studySet.contains("com.google.android.keep"),
                    isSelectedAsDistractingApp = distractingSet.contains("com.google.android.keep")
                ),
                InstalledAppInfo(
                    packageName = "org.khanacademy.android",
                    appName = "Khan Academy",
                    categoryTag = "Educational",
                    isSelectedAsStudyApp = studySet.contains("org.khanacademy.android"),
                    isSelectedAsDistractingApp = distractingSet.contains("org.khanacademy.android")
                ),
                InstalledAppInfo(
                    packageName = "com.google.android.apps.books",
                    appName = "Google Play Books (E-book Reader)",
                    categoryTag = "E-book Reader",
                    isSelectedAsStudyApp = studySet.contains("com.google.android.apps.books"),
                    isSelectedAsDistractingApp = distractingSet.contains("com.google.android.apps.books")
                )
            )
            val existingPackages = discovered.map { it.packageName }.toSet()
            discovered + curatedFallbacks.filter { it.packageName !in existingPackages }
        }

        resultList.sortedWith(
            compareByDescending<InstalledAppInfo> { it.isSelectedAsStudyApp || it.isSelectedAsDistractingApp }
                .thenBy { it.appName.lowercase() }
        )
    }

    private fun inferCategoryTag(packageName: String, label: String): String {
        val text = "${packageName.lowercase()} ${label.lowercase()}"
        return when {
            text.contains("pdf") || text.contains("acrobat") || text.contains("docs") -> "PDF Reader"
            text.contains("note") || text.contains("keep") || text.contains("notion") || text.contains("obsidian") -> "Notes Application"
            text.contains("book") || text.contains("kindle") || text.contains("reader") -> "E-book Reader"
            text.contains("edu") || text.contains("learn") || text.contains("khan") || text.contains("anki") || text.contains("calc") -> "Educational"
            text.contains("youtube") || text.contains("game") || text.contains("social") || text.contains("video") || text.contains("chrome") -> "Browser / Media"
            else -> "Installed App"
        }
    }

    fun launchTargetApplication(packageName: String): Result<Unit> = runCatching {
        if (packageName.isBlank()) {
            return@runCatching
        }
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } else {
            // Graceful fallback to Play Store listing if the selected study package is not installed
            val marketIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(marketIntent)
        }
    }

    fun isPackageInstalled(packageName: String): Boolean {
        if (packageName.isBlank()) return false
        return context.packageManager.getLaunchIntentForPackage(packageName) != null
    }
}
