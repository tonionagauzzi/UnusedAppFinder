package com.vitantonio.nagauzzi.unusedappfinder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitantonio.nagauzzi.unusedappfinder.model.AppUsage
import com.vitantonio.nagauzzi.unusedappfinder.usecase.GetFilteredAndSortedAppUsages
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UnusedAppListViewModel
    @Inject
    constructor(
        private val getFilteredAndSortedAppUsages: GetFilteredAndSortedAppUsages,
    ) : ViewModel() {
        private val mutableAppUsageList = MutableStateFlow<List<AppUsage>>(emptyList())
        val appUsageList: StateFlow<List<AppUsage>> = mutableAppUsageList

        private val mutableRequestingPermission = MutableStateFlow(false)
        val requestingPermission: StateFlow<Boolean> = mutableRequestingPermission

        private val mutableIsReloading = MutableStateFlow(false)
        val isReloading: StateFlow<Boolean> = mutableIsReloading

        private var reloadJob: Job? = null

        fun reload() {
            reloadJob?.cancel()
            reloadJob =
                viewModelScope.launch {
                    mutableIsReloading.value = true
                    val result = getFilteredAndSortedAppUsages()
                    // 取り消された読み込みの結果で、新しい読み込みの状態を上書きしない
                    ensureActive()
                    result.onSuccess { appUsageList ->
                        mutableRequestingPermission.value = false
                        mutableAppUsageList.value = appUsageList
                    }.onFailure { exception ->
                        if (exception is SecurityException) {
                            mutableRequestingPermission.value = true
                        }
                    }
                    mutableIsReloading.value = false
                }
        }
    }
