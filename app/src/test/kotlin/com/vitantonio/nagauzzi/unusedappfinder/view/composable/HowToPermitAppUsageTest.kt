package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.junit.jupiter.RobolectricExtension

@ExtendWith(RobolectricExtension::class)
class HowToPermitAppUsageTest {
    @Test
    @DisplayName("権限の案内が表示されているとき、ボタンを押せば、押したことが1回伝わる")
    fun notifiesClickOnce() = runComposeUiTest {
        // Given
        var clickCount = 0
        setContent {
            HowToPermitAppUsage(onClick = { clickCount++ })
        }
        val button = onNode(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        button.assertIsDisplayed()

        // When
        button.performClick()

        // Then
        assertEquals(1, clickCount)
    }
}
