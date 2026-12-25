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
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.vitantonio.nagauzzi.unusedappfinder.R
import com.vitantonio.nagauzzi.unusedappfinder.extension.getString
import com.vitantonio.nagauzzi.unusedappfinder.view.model.AppUsageUiModel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.junit.jupiter.RobolectricExtension
import java.time.Instant

@ExtendWith(RobolectricExtension::class)
class UnusedAppListTest {
    @Test
    @DisplayName("アプリの一覧を渡せば、すべてのアプリの名前と日付がタップできる状態で表示される")
    fun showsClickableNamesAndDates() = runComposeUiTest {
        // Given
        val context: Context = RuntimeEnvironment.getApplication()
        val datePattern = context.getString(R.string.format_date)
        val appUsageList = AppUsageUiModel.dummyList()

        // When
        setContent {
            UnusedAppStatelessList(
                modifier = Modifier,
                appUsageList = appUsageList,
                onColumnClicked = {}
            )
        }

        // Then
        appUsageList.forEach {
            val node = onNodeWithText(it.name)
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
    @DisplayName("修飾子を渡せば、一覧の一番外側だけに付く")
    fun appliesModifierOnlyToOutermostLayout() = runComposeUiTest {
        // When
        setContent {
            UnusedAppStatelessList(
                modifier = Modifier.testTag("list"),
                appUsageList = AppUsageUiModel.dummyList(),
                onColumnClicked = {}
            )
        }

        // Then
        onAllNodesWithTag("list", useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    @DisplayName("アプリの一覧が表示されているとき、文字の外側にあるセルの端を押せば、そのアプリのパッケージ名が伝わる")
    fun notifiesPackageNameWhenCellEdgeIsClicked() = runComposeUiTest {
        // Given
        val clickedPackageNames = mutableListOf<String>()
        setContent {
            UnusedAppStatelessList(
                modifier = Modifier.width(200.dp),
                appUsageList = AppUsageUiModel.dummyList(),
                onColumnClicked = { clickedPackageNames += it }
            )
        }

        // When
        onNodeWithText("name1").performTouchInput { click(centerRight) }

        // Then
        onNodeWithText("name1").assertWidthIsEqualTo(192.dp)
        assertEquals(listOf("packageName1"), clickedPackageNames)
    }
}
