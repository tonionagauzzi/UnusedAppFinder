package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import android.content.Context
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.vitantonio.nagauzzi.unusedappfinder.R
import com.vitantonio.nagauzzi.unusedappfinder.extension.getString
import com.vitantonio.nagauzzi.unusedappfinder.view.model.AppUsageUiModel
import org.junit.Assert.assertEquals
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

    @Test
    fun `修飾子を渡せば、一覧の一番外側だけに付く`() {
        // When
        composeTestRule.setContent {
            UnusedAppStatelessList(
                modifier = Modifier.testTag("list"),
                appUsageList = AppUsageUiModel.dummyList(),
                onColumnClicked = {}
            )
        }

        // Then
        composeTestRule.onAllNodesWithTag("list", useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun `アプリの一覧が表示されているとき、文字の外側にあるセルの端を押せば、そのアプリのパッケージ名が伝わる`() {
        // Given
        val clickedPackageNames = mutableListOf<String>()
        composeTestRule.setContent {
            UnusedAppStatelessList(
                modifier = Modifier.width(200.dp),
                appUsageList = AppUsageUiModel.dummyList(),
                onColumnClicked = { clickedPackageNames += it }
            )
        }

        // When
        composeTestRule.onNodeWithText("name1").performTouchInput { click(centerRight) }

        // Then
        composeTestRule.onNodeWithText("name1").assertWidthIsEqualTo(192.dp)
        assertEquals(listOf("packageName1"), clickedPackageNames)
    }
}
