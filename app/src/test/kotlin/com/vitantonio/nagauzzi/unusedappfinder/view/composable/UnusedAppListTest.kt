package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import android.content.Context
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.vitantonio.nagauzzi.unusedappfinder.R
import com.vitantonio.nagauzzi.unusedappfinder.extension.getString
import com.vitantonio.nagauzzi.unusedappfinder.view.model.AppUsageUiModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.time.Instant

@RunWith(RobolectricTestRunner::class)
class UnusedAppListTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `アプリの一覧を渡せば、すべてのアプリの名前と日付がタップできる状態で表示される`() {
        // Given
        val context: Context = RuntimeEnvironment.getApplication()
        val datePattern = context.getString(R.string.format_date)
        val appUsageList = AppUsageUiModel.dummyList()

        // When
        composeTestRule.setContent {
            UnusedAppStatelessList(
                modifier = Modifier,
                appUsageList = appUsageList,
                onColumnClicked = {}
            )
        }

        // Then
        appUsageList.forEach {
            val node = composeTestRule.onNodeWithText(it.name)
            node.assertIsDisplayed()
            node.assertTextContains(it.name)
            node.assertTextContains(
                it.lastUsedTime?.let(Instant::ofEpochMilli)?.getString(datePattern)
                    ?: context.getString(R.string.label_unknown)
            )
            node.assertTextContains(Instant.ofEpochMilli(it.installedTime).getString(datePattern))
            node.assertHasClickAction()
        }
    }
}
