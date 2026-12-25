package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.robolectric.RuntimeEnvironment
import org.robolectric.junit.jupiter.RobolectricExtension

@ExtendWith(RobolectricExtension::class)
class AppUsageTextGroupTest {
    @ParameterizedTest(name = "端末の言語が{0}のとき、{displayName}", quoteTextArguments = false)
    @CsvSource(
        "en, 08 Jun 2019, 13 Feb 2019",
        "ja, 2019/06/08, 2019/02/13"
    )
    @DisplayName("アプリの情報を渡せば、名前と端末の言語の書式の日付が表示される")
    fun showsNameAndDatesInLocalizedFormat(
        language: String,
        lastUsedDate: String,
        installedDate: String,
    ) {
        // Given
        RuntimeEnvironment.setQualifiers(language)

        runComposeUiTest {
            // When
            setContent {
                AppUsageTextGroup(
                    name = "AppName",
                    // 2019/06/08 22:20:00 (JST)
                    lastUsedTime = 1560000000000L,
                    // 2019/02/13 04:33:20 (JST)
                    installedTime = 1550000000000L
                )
            }

            // Then
            onNodeWithText("AppName").assertIsDisplayed()
            onNodeWithText(lastUsedDate).assertIsDisplayed()
            onNodeWithText(installedDate).assertIsDisplayed()
        }
    }

    @ParameterizedTest(name = "端末の言語が{0}で、{displayName}", quoteTextArguments = false)
    @CsvSource(
        "en, unknown",
        "ja, 取得不可"
    )
    @DisplayName("最終利用日時がないとき、アプリの情報を渡せば、最終起動日に端末の言語で取得不可と表示される")
    fun showsLocalizedUnknownWhenLastUsedTimeIsNull(language: String, unknown: String) {
        // Given
        RuntimeEnvironment.setQualifiers(language)

        runComposeUiTest {
            // When
            setContent {
                AppUsageTextGroup(
                    name = "AppName",
                    lastUsedTime = null,
                    installedTime = 1550000000000L
                )
            }

            // Then
            onNodeWithText(unknown).assertIsDisplayed()
        }
    }
}
