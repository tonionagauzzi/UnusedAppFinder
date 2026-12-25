package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HowToPermitAppUsageTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `権限の案内が表示されているとき、ボタンを押せば、押したことが1回伝わる`() {
        // Given
        var clickCount = 0
        composeTestRule.setContent {
            HowToPermitAppUsage(onClick = { clickCount++ })
        }
        val button = composeTestRule.onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        button.assertIsDisplayed()

        // When
        button.performClick()

        // Then
        assertEquals(1, clickCount)
    }
}
