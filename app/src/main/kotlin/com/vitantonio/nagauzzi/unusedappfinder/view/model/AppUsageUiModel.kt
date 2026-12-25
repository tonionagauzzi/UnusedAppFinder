package com.vitantonio.nagauzzi.unusedappfinder.view.model

import android.content.Context
import android.graphics.drawable.Drawable
import com.vitantonio.nagauzzi.unusedappfinder.model.AppUsage

data class AppUsageUiModel(
    val name: String,
    val packageName: String,
    val icon: Drawable?,
    val installedTime: Long,
    val lastUsedTime: Long?,
) {
    companion object {
        fun dummyList(icon: Drawable? = null) = AppUsage.dummyList().map { it.toUiModel(icon) }
    }
}

fun AppUsage.toUiModel(context: Context): AppUsageUiModel {
    val packageManager = context.packageManager
    val icon = runCatching {
        packageManager.getApplicationIcon(packageName)
    }.getOrNull()
    return toUiModel(icon)
}

fun AppUsage.toUiModel(icon: Drawable?): AppUsageUiModel = AppUsageUiModel(
    name = name,
    packageName = packageName,
    icon = icon,
    installedTime = installedTime,
    lastUsedTime = lastUsedTime
)
