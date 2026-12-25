package com.vitantonio.nagauzzi.unusedappfinder.usecase

import com.vitantonio.nagauzzi.unusedappfinder.model.AppUsage
import com.vitantonio.nagauzzi.unusedappfinder.repository.AppUsageRepository
import javax.inject.Inject

class GetFilteredAndSortedAppUsages
    @Inject
    constructor(
        private val appUsageRepository: AppUsageRepository,
    ) {
        operator fun invoke(): Result<List<AppUsage>> =
            runCatching {
                appUsageRepository.get()
                    .filter { appUsage -> appUsage.enableUninstall }
                    .sortedByDescending { appUsage ->
                        if (appUsage.lastUsedTime > 0) appUsage.lastUsedTime else appUsage.installedTime
                    }
            }
    }
