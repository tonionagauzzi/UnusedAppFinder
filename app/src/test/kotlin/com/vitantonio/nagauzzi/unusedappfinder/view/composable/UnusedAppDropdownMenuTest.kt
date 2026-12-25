package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import android.content.Context
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.vitantonio.nagauzzi.unusedappfinder.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class UnusedAppDropdownMenuTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `メニューが開いているとき、項目を押せば、押した項目の処理が呼ばれてメニューを閉じる通知が届く`() {
        // Given
        val context: Context = RuntimeEnvironment.getApplication()
        var clickAboutThisAppCount = 0
        var clickOpenSourceLicensesCount = 0
        var dismissCount = 0
        composeTestRule.setContent {
            UnusedAppDropdownMenu(
                isMenuExpanded = true,
                onClickAboutThisApp = { clickAboutThisAppCount++ },
                onClickOpenSourceLicenses = { clickOpenSourceLicensesCount++ },
                onDismiss = { dismissCount++ }
            )
        }

        // When
        composeTestRule.onNodeWithText(context.getString(R.string.label_about)).performClick()

        // Then
        assertEquals(1, clickAboutThisAppCount)
        assertEquals(0, clickOpenSourceLicensesCount)
        assertEquals(1, dismissCount)

        // When
        composeTestRule.onNodeWithText(context.getString(R.string.label_oss_license)).performClick()

        // Then
        assertEquals(1, clickAboutThisAppCount)
        assertEquals(1, clickOpenSourceLicensesCount)
        assertEquals(2, dismissCount)
    }
}
