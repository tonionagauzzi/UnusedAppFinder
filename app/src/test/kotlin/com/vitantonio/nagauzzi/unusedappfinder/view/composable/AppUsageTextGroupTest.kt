package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import android.content.Context
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.vitantonio.nagauzzi.unusedappfinder.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class AppUsageTextGroupTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "en")
    fun `端末の言語が英語のとき、アプリの情報を渡せば、名前と英語の書式の日付が表示される`() {
        // When
        composeTestRule.setContent {
            AppUsageTextGroup(
                modifier = Modifier,
                name = "AppName",
                lastUsedTime = 1560000000000L, // 2019/06/08 22:20:00 (JST)
                installedTime = 1550000000000L // 2019/02/13 04:33:20 (JST)
            )
        }

        // Then
        composeTestRule.onNodeWithText("AppName").assertIsDisplayed()
        composeTestRule.onNodeWithText("08 Jun 2019").assertIsDisplayed()
        composeTestRule.onNodeWithText("13 Feb 2019").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "ja")
    fun `端末の言語が日本語のとき、アプリの情報を渡せば、名前と日本語の書式の日付が表示される`() {
        // When
        composeTestRule.setContent {
            AppUsageTextGroup(
                modifier = Modifier,
                name = "AppName",
                lastUsedTime = 1560000000000L, // 2019/06/08 22:20:00 (JST)
                installedTime = 1550000000000L // 2019/02/13 04:33:20 (JST)
            )
        }

        // Then
        composeTestRule.onNodeWithText("AppName").assertIsDisplayed()
        composeTestRule.onNodeWithText("2019/06/08").assertIsDisplayed()
        composeTestRule.onNodeWithText("2019/02/13").assertIsDisplayed()
    }

    @Test
    fun `最終利用日時がないとき、アプリの情報を渡せば、最終起動日に取得不可と表示される`() {
        // Given
        val context: Context = RuntimeEnvironment.getApplication()

        // When
        composeTestRule.setContent {
            AppUsageTextGroup(
                modifier = Modifier,
                name = "AppName",
                lastUsedTime = null,
                installedTime = 1550000000000L
            )
        }

        // Then
        composeTestRule.onNodeWithText(context.getString(R.string.label_unknown)).assertIsDisplayed()
    }
}
