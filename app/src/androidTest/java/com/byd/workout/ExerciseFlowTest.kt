package com.byd.workout

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.byd.workout.data.Seed
import com.byd.workout.data.SessionState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExerciseFlowTest {
    private val resetState = object : ExternalResource() {
        override fun before() {
            val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as BydApp
            val c = app.container
            runBlocking {
                Seed.defaultWeek.forEachIndexed { day, names -> c.planRepository.saveDay(day, names) }
                c.sessionRepository.update { SessionState() }
                c.sessionRepository.state.first { !it.active }
            }
        }
    }

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(resetState).around(composeRule)

    private fun waitForTag(tag: String) = composeRule.waitUntil(5_000) {
        composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    }

    private fun startMonday() {
        waitForTag("day-chip-0")
        composeRule.onNodeWithTag("day-chip-0").performClick()
        composeRule.onNodeWithTag("start-button").assertIsEnabled().performClick()
        waitForTag("set-row-0")
    }

    @Test
    fun startIsDisabledOnARestDay() {
        waitForTag("day-chip-2")
        composeRule.onNodeWithTag("day-chip-2").performClick()
        composeRule.onNodeWithTag("day-chip-2").assertIsSelected()
        composeRule.onNodeWithTag("start-button").assertIsNotEnabled()

        composeRule.onNodeWithTag("day-chip-0").performClick()
        composeRule.onNodeWithTag("start-button").assertIsEnabled()
    }

    @Test
    fun nextSetTwiceGivesThreeSetsWithTheThirdOutlined() {
        startMonday()
        composeRule.onNodeWithTag("next-set").performClick()
        composeRule.onNodeWithTag("next-set").performClick()

        composeRule.onNodeWithTag("set-row-2").assertIsDisplayed().assertIsSelected()
        composeRule.onNodeWithTag("set-row-0").assertIsNotSelected()
        composeRule.onNodeWithTag("set-row-1").assertIsNotSelected()
        composeRule.onNodeWithTag("set-row-3").assertDoesNotExist()
    }

    @Test
    fun finishTrainingReturnsToStartAndShowsTheEntriesInHistory() {
        startMonday()
        val marker = "ui-test ${System.currentTimeMillis()}"
        composeRule.onNodeWithTag("set-field-0").performTextInput(marker)

        repeat(4) { composeRule.onNodeWithTag("next-exercise").performClick() }

        waitForTag("start-button")
        composeRule.onNodeWithTag("start-button").assertIsDisplayed()

        val historyLabel = composeRule.activity.getString(R.string.tab_history)
        composeRule.onAllNodesWithText(historyLabel)[0].performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithText(marker).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
