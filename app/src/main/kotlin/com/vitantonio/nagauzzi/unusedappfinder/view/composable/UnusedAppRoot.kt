package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitantonio.nagauzzi.unusedappfinder.viewmodel.UnusedAppListViewModel

@Composable
fun UnusedAppRoot(
    modifier: Modifier,
    unusedAppListViewModel: UnusedAppListViewModel,
) {
    val requestingPermission by unusedAppListViewModel.requestingPermission.collectAsStateWithLifecycle()
    if (requestingPermission) {
        HowToPermitAppUsage(modifier)
    } else {
        UnusedAppList(modifier, unusedAppListViewModel)
    }
}
