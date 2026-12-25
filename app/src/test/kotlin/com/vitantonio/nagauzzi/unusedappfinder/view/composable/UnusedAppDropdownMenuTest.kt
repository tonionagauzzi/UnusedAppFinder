package com.vitantonio.nagauzzi.unusedappfinder.view.composable

import android.content.Context
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.vitantonio.nagauzzi.unusedappfinder.R
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.junit.jupiter.RobolectricExtension

@ExtendWith(RobolectricExtension::class)
class UnusedAppDropdownMenuTest {
    @Test
    @DisplayName("メニューが開いているとき、項目を押せば、押した項目の処理が呼ばれてメニューを閉じる通知が届く")
    fun notifiesClickedItemAndDismissal() = runComposeUiTest {
        // Given
        val context: Context = RuntimeEnvironment.getApplication()
        var clickAboutThisAppCount = 0
        var clickOpenSourceLicensesCount = 0
        var dismissCount = 0
        setContent {
            UnusedAppDropdownMenu(
                isMenuExpanded = true,
                onClickAboutThisApp = { clickAboutThisAppCount++ },
                onClickOpenSourceLicenses = { clickOpenSourceLicensesCount++ },
                onDismiss = { dismissCount++ }
            )
        }

        // When
        onNodeWithText(context.getString(R.string.label_about)).performClick()

        // Then
        assertEquals(1, clickAboutThisAppCount)
        assertEquals(0, clickOpenSourceLicensesCount)
        assertEquals(1, dismissCount)

        // When
        onNodeWithText(context.getString(R.string.label_oss_license)).performClick()

        // Then
        assertEquals(1, clickAboutThisAppCount)
        assertEquals(1, clickOpenSourceLicensesCount)
        assertEquals(2, dismissCount)
    }
}
