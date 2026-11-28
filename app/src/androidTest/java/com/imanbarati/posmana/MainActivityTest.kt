package com.imanbarati.posmana

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun navigation_and_search_are_visible() {
        composeRule.onNodeWithText("پوزمانا").assertExists()
        composeRule.onNodeWithText("نوشته ها").assertExists()
        composeRule.onNodeWithText("صفحات").assertExists()
        composeRule.onNodeWithText("جستجو").assertExists()
    }

    @Test
    fun switching_tabs_keeps_navigation_visible() {
        composeRule.onNodeWithText("صفحات").performClick()
        composeRule.onNodeWithText("نوشته ها").assertExists()
        composeRule.onNodeWithText("صفحات").assertExists()
    }
}
