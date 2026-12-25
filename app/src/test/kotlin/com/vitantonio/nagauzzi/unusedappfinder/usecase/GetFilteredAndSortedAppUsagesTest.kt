package com.vitantonio.nagauzzi.unusedappfinder.usecase

import com.vitantonio.nagauzzi.unusedappfinder.model.AppUsage
import com.vitantonio.nagauzzi.unusedappfinder.repository.mock.CancelledAppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.repository.mock.ErrorAppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.repository.mock.MockAppUsageRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class GetFilteredAndSortedAppUsagesTest {
    @Test
    @DisplayName("アプリの一覧を取得できるとき、呼び出せば、最近使った順の一覧になる")
    fun returnsAppUsagesSortedByMostRecentlyUsed() = runTest {
        // Given
        val getFilteredAndSortedAppUsages = GetFilteredAndSortedAppUsages(MockAppUsageRepository(AppUsage.dummyList()))

        // When
        val result = getFilteredAndSortedAppUsages()

        // Then
        assertEquals(AppUsage.dummyList().reversed(), result.getOrThrow())
    }

    @Test
    @DisplayName("最終利用日時がないアプリがあるとき、呼び出せば、そのアプリはインストール日時の位置に並ぶ")
    fun sortsAppUsageWithoutLastUsedTimeByInstalledTime() = runTest {
        // Given
        val usedBefore = createAppUsage(name = "usedBefore", installedTime = 100L, lastUsedTime = 200L)
        val neverUsed = createAppUsage(name = "neverUsed", installedTime = 300L, lastUsedTime = null)
        val usedAfter = createAppUsage(name = "usedAfter", installedTime = 100L, lastUsedTime = 400L)
        val getFilteredAndSortedAppUsages =
            GetFilteredAndSortedAppUsages(MockAppUsageRepository(listOf(usedBefore, neverUsed, usedAfter)))

        // When
        val result = getFilteredAndSortedAppUsages()

        // Then
        assertEquals(listOf(usedAfter, neverUsed, usedBefore), result.getOrThrow())
    }

    @Test
    @DisplayName("アプリの一覧の取得で例外が起きるとき、呼び出せば、失敗の結果になる")
    fun returnsFailureWhenRepositoryThrows() = runTest {
        // Given
        val getFilteredAndSortedAppUsages = GetFilteredAndSortedAppUsages(ErrorAppUsageRepository())

        // When
        val result = getFilteredAndSortedAppUsages()

        // Then
        assertTrue(result.exceptionOrNull() is IllegalStateException)
    }

    @Test
    @DisplayName("アプリの一覧の取得が取り消されたとき、呼び出せば、失敗の結果にならずに取り消しの例外が投げられる")
    fun rethrowsCancellationException() = runTest {
        // Given
        val getFilteredAndSortedAppUsages = GetFilteredAndSortedAppUsages(CancelledAppUsageRepository())

        // When
        val exception = runCatching { getFilteredAndSortedAppUsages() }.exceptionOrNull()

        // Then
        assertTrue(exception is CancellationException)
    }
}

private fun createAppUsage(name: String, installedTime: Long, lastUsedTime: Long?): AppUsage = AppUsage(
    name = name,
    packageName = "com.example.$name",
    installedTime = installedTime,
    lastUsedTime = lastUsedTime,
    enableUninstall = true
)
