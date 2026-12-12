package com.lifeline.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lifeline.app.core.designsystem.component.ScoreSelector
import com.lifeline.app.core.designsystem.theme.LifelineTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScoreSelectorTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectingScoreUpdatesState() {
        composeRule.setContent {
            var value by remember { mutableStateOf<Int?>(null) }
            LifelineTheme {
                Column {
                    ScoreSelector(value = value, onChange = { value = it })
                    Text("value=${value ?: "none"}")
                }
            }
        }

        composeRule.onNodeWithText("value=none").assertIsDisplayed()
        composeRule.onNodeWithText("3").performClick()
        composeRule.onNodeWithText("value=3").assertIsDisplayed()
    }
}
