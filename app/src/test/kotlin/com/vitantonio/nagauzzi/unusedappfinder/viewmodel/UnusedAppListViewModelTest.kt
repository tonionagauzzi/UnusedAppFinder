@file:OptIn(ExperimentalCoroutinesApi::class)

package com.vitantonio.nagauzzi.unusedappfinder.viewmodel

import com.vitantonio.nagauzzi.unusedappfinder.model.AppUsage
import com.vitantonio.nagauzzi.unusedappfinder.repository.AppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.repository.mock.ErrorAppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.repository.mock.MockAppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.repository.mock.ProhibitedAppUsageRepository
import com.vitantonio.nagauzzi.unusedappfinder.testing.MainDispatcherExtension
import com.vitantonio.nagauzzi.unusedappfinder.usecase.GetFilteredAndSortedAppUsages
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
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
        val viewModel = createViewModel(MockAppUsageRepository())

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
    @DisplayName("読み込み中でないとき、読み込みが終われば、読み込み中でない状態に戻る")
    fun isNotReloadingBeforeAndAfterReload() = runTest {
        // Given
        val viewModel = createViewModel(MockAppUsageRepository())
        assertFalse(viewModel.isReloading.value)

        // When
        viewModel.reload()
        runCurrent()

        // Then
        assertFalse(viewModel.isReloading.value)
    }
}

private fun createViewModel(repository: AppUsageRepository): UnusedAppListViewModel =
    UnusedAppListViewModel(GetFilteredAndSortedAppUsages(repository))
