package com.vitantonio.nagauzzi.unusedappfinder.repository.mock

import com.vitantonio.nagauzzi.unusedappfinder.model.AppUsage
import com.vitantonio.nagauzzi.unusedappfinder.repository.AppUsageRepository
import kotlinx.coroutines.CancellationException

class MockAppUsageRepository(
    private val appUsageList: List<AppUsage>,
) : AppUsageRepository {
    override suspend fun get(): List<AppUsage> = appUsageList
}

class ProhibitedAppUsageRepository : AppUsageRepository {
    override suspend fun get(): List<AppUsage> {
        throw SecurityException("Dummy security exception")
    }
}

class ErrorAppUsageRepository : AppUsageRepository {
    override suspend fun get(): List<AppUsage> {
        throw IllegalStateException("Dummy illegal state exception")
    }
}

class CancelledAppUsageRepository : AppUsageRepository {
    override suspend fun get(): List<AppUsage> {
        throw CancellationException("Dummy cancellation exception")
    }
}
