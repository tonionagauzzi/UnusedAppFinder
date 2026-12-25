package com.vitantonio.nagauzzi.unusedappfinder.model

data class AppUsage(
    val name: String,
    val packageName: String,
    val installedTime: Long,
    val lastUsedTime: Long?,
    val enableUninstall: Boolean,
) {
    companion object {
        fun dummyList() = List(5) { index ->
            AppUsage(
                name = "name$index",
                packageName = "packageName$index",
                installedTime = index * 86400000L,
                lastUsedTime = if (index == 0) null else index * 86400000L,
                enableUninstall = true
            )
        }
    }
}
