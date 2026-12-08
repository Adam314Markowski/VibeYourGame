package com.byd.workout.ui.plan

import org.junit.Assert.assertEquals
import org.junit.Test

class PlanEditLogicTest {
    @Test
    fun cleanNames_dropsEmptyAndTrims() {
        assertEquals(
            listOf("Bench press", "Dips"),
            PlanEditViewModel.cleanNames(listOf(" Bench press ", "", "   ", "Dips")),
        )
    }

    @Test
    fun allEmpty_becomesRestDay() {
        assertEquals(emptyList<String>(), PlanEditViewModel.cleanNames(listOf("", " ")))
    }
}
