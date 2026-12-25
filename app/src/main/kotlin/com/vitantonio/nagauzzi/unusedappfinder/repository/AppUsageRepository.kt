package com.vitantonio.nagauzzi.unusedappfinder.repository

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import com.vitantonio.nagauzzi.unusedappfinder.extension.minusMonths
import com.vitantonio.nagauzzi.unusedappfinder.extension.resetDateToStartDayOfMonth
import com.vitantonio.nagauzzi.unusedappfinder.extension.resetTimeToEndOfDay
import com.vitantonio.nagauzzi.unusedappfinder.extension.resetTimeToStartOfDay
import com.vitantonio.nagauzzi.unusedappfinder.model.AppUsage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject

private const val VALID_TIMESTAMP_THRESHOLD = 946652400000L // 2000/01/01 00:00:00

private data class PackageUsage(
    val packageName: String,
    val lastUsedTime: Long,
)

interface AppUsageRepository {
    suspend fun get(): List<AppUsage>
}

class AppUsageRepositoryImpl
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
    ) : AppUsageRepository {
        override suspend fun get(): List<AppUsage> = withContext(Dispatchers.IO) {
            val packageUsages = getPackageUsages()
            val installedApps = getInstalledApps()
            createAppUsageList(installedApps, packageUsages)
        }

        private fun getPackageUsages(): Map<String, PackageUsage> {
            val usageStatsManager = context.getSystemService(UsageStatsManager::class.java)
            val today = Instant.now()
            val to = today.resetTimeToEndOfDay()
            val from = today.minusMonths(5)
                .resetDateToStartDayOfMonth()
                .resetTimeToStartOfDay()
            val queryUsageStats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_MONTHLY,
                from.toEpochMilli(),
                to.toEpochMilli()
            )
            if (queryUsageStats.isEmpty()) {
                throw SecurityException("UsageStatsManager.queryUsageStats() returned empty list.")
            }

            return queryUsageStats
                .filter { it.lastTimeUsed >= VALID_TIMESTAMP_THRESHOLD }
                .groupBy { it.packageName }
                .mapValues { (packageName, stats) ->
                    PackageUsage(packageName, stats.maxOf { it.lastTimeUsed })
                }
        }

        private fun getInstalledApps(): List<ResolveInfo> {
            val packageManager = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            return packageManager.queryIntentActivities(mainIntent, 0)
                .filter { it.activityInfo.packageName != context.packageName }
        }

        private fun createAppUsageList(
            installedApps: List<ResolveInfo>,
            packageUsages: Map<String, PackageUsage>,
        ): List<AppUsage> {
            val packageManager = context.packageManager
            return installedApps.map { resolveInfo ->
                AppUsage(
                    name = resolveInfo.loadLabel(packageManager).toString(),
                    packageName = resolveInfo.activityInfo.packageName,
                    installedTime = packageManager.getPackageInfo(
                        resolveInfo.activityInfo.packageName,
                        0
                    ).firstInstallTime,
                    lastUsedTime = packageUsages[resolveInfo.activityInfo.packageName]?.lastUsedTime ?: 0,
                    enableUninstall = resolveInfo.activityInfo.applicationInfo.isUserApp()
                )
            }
        }
    }

private fun ApplicationInfo.isUserApp(): Boolean {
    val mask = ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
    return flags and mask == 0
}
