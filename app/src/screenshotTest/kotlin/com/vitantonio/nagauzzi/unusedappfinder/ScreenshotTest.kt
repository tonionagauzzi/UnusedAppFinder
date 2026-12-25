package com.vitantonio.nagauzzi.unusedappfinder

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.vitantonio.nagauzzi.unusedappfinder.view.composable.PreviewAppUsageTextGroup
import com.vitantonio.nagauzzi.unusedappfinder.view.composable.PreviewHowToPermitAppUsage
import com.vitantonio.nagauzzi.unusedappfinder.view.composable.PreviewUnusedAppList
import com.vitantonio.nagauzzi.unusedappfinder.view.composable.PreviewUnusedAppTopBar

class ScreenshotTest {
    @PreviewTest
    @Preview(showBackground = true, uiMode = UI_MODE_NIGHT_NO)
    @Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
    @Composable
    fun AppUsageTextGroupScreenshotTest() = PreviewAppUsageTextGroup()

    @PreviewTest
    @Preview(showBackground = true, uiMode = UI_MODE_NIGHT_NO)
    @Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
    @Composable
    fun HowToPermitAppUsageScreenshotTest() = PreviewHowToPermitAppUsage()

    @PreviewTest
    @Preview(showBackground = true, uiMode = UI_MODE_NIGHT_NO)
    @Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
    @Composable
    fun UnusedAppListScreenshotTest() = PreviewUnusedAppList()

    @PreviewTest
    @Preview(showBackground = true, uiMode = UI_MODE_NIGHT_NO)
    @Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
    @Composable
    fun UnusedAppTopBarScreenshotTest() = PreviewUnusedAppTopBar()
}
