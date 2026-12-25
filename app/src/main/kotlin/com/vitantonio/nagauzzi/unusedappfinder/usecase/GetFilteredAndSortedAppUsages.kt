package com.vitantonio.nagauzzi.unusedappfinder.usecase

import com.vitantonio.nagauzzi.unusedappfinder.model.AppUsage
import com.vitantonio.nagauzzi.unusedappfinder.repository.AppUsageRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class GetFilteredAndSortedAppUsages
    @Inject
    constructor(
        private val appUsageRepository: AppUsageRepository,
    ) {
        suspend operator fun invoke(): Result<List<AppUsage>> =
            runCatching {
                appUsageRepository.get()
                    .filter { appUsage -> appUsage.enableUninstall }
                    .sortedByDescending { appUsage -> appUsage.lastUsedTime ?: appUsage.installedTime }
            }.onFailure { exception ->
                if (exception is CancellationException) throw exception
            }
    }
