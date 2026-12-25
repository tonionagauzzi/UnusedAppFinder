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
                    .sortedByDescending { appUsage ->
                        if (appUsage.lastUsedTime > 0) appUsage.lastUsedTime else appUsage.installedTime
                    }
            }.onFailure { exception ->
                // 取り消しを失敗として返すと、取り消された呼び出し元が処理を続けてしまうため
                if (exception is CancellationException) throw exception
            }
    }
