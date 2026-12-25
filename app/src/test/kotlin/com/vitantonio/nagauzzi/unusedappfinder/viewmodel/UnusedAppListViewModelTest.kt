@file:OptIn(ExperimentalCoroutinesApi::class)

package com.vitantonio.nagauzzi.unusedappfinder.viewmodel

import com.vitantonio.nagauzzi.unusedappfinder.model.AppUsage
import com.vitantonio.nagauzzi.unusedappfinder.repository.AppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.repository.mock.ErrorAppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.repository.mock.MockAppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.repository.mock.ProhibitedAppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.testing.MainDispatcherExtension
import com.vitantonio.nagauzzi.unusedappfinder.usecase.GetFilteredAndSortedAppUsages
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.completeWith
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

@ExtendWith(MainDispatcherExtension::class)
class UnusedAppListViewModelTest {
    @Test
    @DisplayName("アプリの一覧を取得できるとき、読み込めば、最近使った順の一覧になる")
    fun showsAppUsagesSortedByMostRecentlyUsed() = runTest {
        // Given
        val viewModel = createViewModel(MockAppUsageRepository(AppUsage.dummyList()))

        // When
        viewModel.reload()
        runCurrent()

        // Then
        assertEquals(AppUsage.dummyList().reversed(), viewModel.appUsageList.value)
    }

    @Test
    @DisplayName("使用状況へのアクセスが許可されていないとき、読み込めば、許可を求める状態になる")
    fun requestsPermissionWhenUsageAccessIsProhibited() = runTest {
        // Given
        val viewModel = createViewModel(ProhibitedAppUsageRepository())

        // When
        viewModel.reload()
        runCurrent()

        // Then
        assertTrue(viewModel.requestingPermission.value)
    }

    @Test
    @DisplayName("権限と関係のない例外が起きるとき、読み込んでも、許可を求める状態にならない")
    fun doesNotRequestPermissionOnOtherErrors() = runTest {
        // Given
        val viewModel = createViewModel(ErrorAppUsageRepository())

        // When
        viewModel.reload()
        runCurrent()

        // Then
        assertFalse(viewModel.requestingPermission.value)
    }

    @Test
    @DisplayName("読み込みを始めたとき、読み込みが終われば、読み込み中でない状態に戻る")
    fun isReloadingUntilReloadFinishes() = runTest {
        // Given
        val repository = SlowAppUsageRepository()
        val viewModel = createViewModel(repository)
        assertFalse(viewModel.isReloading.value)
        viewModel.reload()
        runCurrent()
        assertTrue(viewModel.isReloading.value)

        // When
        repository.finish(call = 0, Result.success(AppUsage.dummyList()))
        runCurrent()

        // Then
        assertFalse(viewModel.isReloading.value)
    }

    @Test
    @DisplayName("読み込み中のとき、もう一度読み込めば、1回目の結果は捨てられて2回目の結果だけが反映される")
    fun reflectsOnlyLatestReload() = runTest {
        // Given
        val (firstAppUsage, secondAppUsage) = AppUsage.dummyList()
        val repository = SlowAppUsageRepository()
        val viewModel = createViewModel(repository)
        viewModel.reload()
        runCurrent()

        // When
        viewModel.reload()
        runCurrent()
        repository.finish(call = 0, Result.success(listOf(firstAppUsage)))
        runCurrent()

        // Then
        assertTrue(viewModel.isReloading.value)
        assertEquals(emptyList<AppUsage>(), viewModel.appUsageList.value)

        // When
        repository.finish(call = 1, Result.success(listOf(secondAppUsage)))
        runCurrent()

        // Then
        assertFalse(viewModel.isReloading.value)
        assertEquals(listOf(secondAppUsage), viewModel.appUsageList.value)
    }

    @Test
    @DisplayName("もう一度読み込んで1回目が取り消されたとき、1回目が例外で終わっても、読み込み中のままで許可を求める状態にならない")
    fun ignoresFailureOfCancelledReload() = runTest {
        // Given
        val repository = SlowAppUsageRepository()
        val viewModel = createViewModel(repository)
        viewModel.reload()
        runCurrent()
        viewModel.reload()
        runCurrent()

        // When
        repository.finish(call = 0, Result.failure(SecurityException("Dummy security exception")))
        runCurrent()

        // Then
        assertTrue(viewModel.isReloading.value)
        assertFalse(viewModel.requestingPermission.value)
    }
}

private class SlowAppUsageRepository : AppUsageRepository {
    private val calls = mutableListOf<CompletableDeferred<List<AppUsage>>>()

    // 端末への問い合わせは取り消しても途中で止まらないため、取り消した後に終わる状況を作る
    override suspend fun get(): List<AppUsage> = withContext(NonCancellable) {
        val call = CompletableDeferred<List<AppUsage>>()
        calls += call
        call.await()
    }

    fun finish(call: Int, result: Result<List<AppUsage>>) {
        calls[call].completeWith(result)
    }
}

private fun createViewModel(repository: AppUsageRepository): UnusedAppListViewModel =
    UnusedAppListViewModel(GetFilteredAndSortedAppUsages(repository))
