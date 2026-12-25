package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.vitantonio.nagauzzi.unusedappfinder.R
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.junit.jupiter.RobolectricExtension

@ExtendWith(RobolectricExtension::class)
class AppUsageTextGroupTest {
    @Test
    @Config(qualifiers = "en")
    @DisplayName("端末の言語が英語のとき、アプリの情報を渡せば、名前と英語の書式の日付が表示される")
    fun showsNameAndDatesInEnglishFormat() = runComposeUiTest {
        // When
        setContent {
            AppUsageTextGroup(
                name = "AppName",
                lastUsedTime = 1560000000000L, // 2019/06/08 22:20:00 (JST)
                installedTime = 1550000000000L // 2019/02/13 04:33:20 (JST)
            )
        }

        // Then
        onNodeWithText("AppName").assertIsDisplayed()
        onNodeWithText("08 Jun 2019").assertIsDisplayed()
        onNodeWithText("13 Feb 2019").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "ja")
    @DisplayName("端末の言語が日本語のとき、アプリの情報を渡せば、名前と日本語の書式の日付が表示される")
    fun showsNameAndDatesInJapaneseFormat() = runComposeUiTest {
        // When
        setContent {
            AppUsageTextGroup(
                name = "AppName",
                lastUsedTime = 1560000000000L, // 2019/06/08 22:20:00 (JST)
                installedTime = 1550000000000L // 2019/02/13 04:33:20 (JST)
            )
        }

        // Then
        onNodeWithText("AppName").assertIsDisplayed()
        onNodeWithText("2019/06/08").assertIsDisplayed()
        onNodeWithText("2019/02/13").assertIsDisplayed()
    }

    @Test
    @DisplayName("最終利用日時がないとき、アプリの情報を渡せば、最終起動日に取得不可と表示される")
    fun showsUnknownWhenLastUsedTimeIsNull() = runComposeUiTest {
        // Given
        val context: Context = RuntimeEnvironment.getApplication()

        // When
        setContent {
            AppUsageTextGroup(
                name = "AppName",
                lastUsedTime = null,
                installedTime = 1550000000000L
            )
        }

        // Then
        onNodeWithText(context.getString(R.string.label_unknown)).assertIsDisplayed()
    }
}
