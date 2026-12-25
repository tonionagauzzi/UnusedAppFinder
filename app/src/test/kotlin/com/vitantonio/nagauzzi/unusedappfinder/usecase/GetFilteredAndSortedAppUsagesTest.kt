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
        val getFilteredAndSortedAppUsages = GetFilteredAndSortedAppUsages(MockAppUsageRepository())

        // When
        val result = getFilteredAndSortedAppUsages()

        // Then
        assertEquals(AppUsage.dummyList().reversed(), result.getOrThrow())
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
