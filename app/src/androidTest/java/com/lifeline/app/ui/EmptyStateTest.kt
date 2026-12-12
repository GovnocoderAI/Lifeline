package com.lifeline.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lifeline.app.core.designsystem.component.EmptyState
import com.lifeline.app.core.designsystem.theme.LifelineTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EmptyStateTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsTitleAndMessage() {
        composeRule.setContent {
            LifelineTheme {
                EmptyState(
                    icon = Icons.Filled.Home,
                    title = "Nothing here",
                    message = "Add your first activity"
                )
            }
        }

        composeRule.onNodeWithText("Nothing here").assertIsDisplayed()
        composeRule.onNodeWithText("Add your first activity").assertIsDisplayed()
    }
}
