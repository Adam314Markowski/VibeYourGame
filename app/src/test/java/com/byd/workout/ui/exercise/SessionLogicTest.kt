package com.byd.workout.ui.exercise

import com.byd.workout.data.LogDto
import com.byd.workout.data.SessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionLogicTest {
    @Test
    fun buildLog_dropsTrailingEmptySets() {
        val log = SessionLogic.buildLog("Bench press", "60", listOf("8 / 60", "8 / 60", "", "  "))
        assertEquals(listOf("8 / 60", "8 / 60"), log.sets)
    }

    @Test
    fun buildLog_keepsAtLeastOneSet() {
        assertEquals(listOf("—"), SessionLogic.buildLog("Plank", "", listOf("", "", "")).sets)
        assertEquals(listOf("—"), SessionLogic.buildLog("Plank", "", listOf("")).sets)
        assertEquals(listOf("—"), SessionLogic.buildLog("Plank", "", emptyList()).sets)
    }

    @Test
    fun buildLog_emptyMiddleSetGetsDash() {
        val log = SessionLogic.buildLog("Dips", "", listOf("10", "", "8"))
        assertEquals(listOf("10", "—", "8"), log.sets)
    }

    @Test
    fun buildLog_trimsWeightAndSets() {
        val log = SessionLogic.buildLog("Deadlift", "  100 ", listOf(" 5 / 100 ", "5 / 100  "))
        assertEquals(LogDto("Deadlift", "100", listOf("5 / 100", "5 / 100")), log)
    }

    @Test
    fun start_firstIsCurrent_restQueued() {
        val state = SessionLogic.start(SessionState(pickDay = 0), listOf("A", "B", "C"))
        assertTrue(state.active)
        assertEquals("A", state.current)
        assertEquals(listOf("B", "C"), state.upcoming)
        assertEquals(listOf(""), state.sets)
        assertEquals(0, state.currentSet)
        assertEquals("", state.weight)
        assertEquals(emptyList<LogDto>(), state.logs)
        assertEquals(0, state.pickDay)
    }

    @Test
    fun start_onRestDay_doesNothing() {
        val before = SessionState()
        assertSame(before, SessionLogic.start(before, emptyList()))
    }

    @Test
    fun nextSetTwice_givesThreeSets_thirdCurrent() {
        var state = SessionLogic.start(SessionState(), listOf("A"))
        state = SessionLogic.nextSet(SessionLogic.nextSet(state))
        assertEquals(3, state.sets.size)
        assertEquals(2, state.currentSet)
    }

    @Test
    fun setSetAndSelectSet_ignoreBadIndex() {
        val state = SessionLogic.start(SessionState(), listOf("A"))
        assertSame(state, SessionLogic.setSet(state, 3, "x"))
        assertSame(state, SessionLogic.selectSet(state, -1))
        assertEquals(listOf("8 / 60"), SessionLogic.setSet(state, 0, "8 / 60").sets)
    }

    @Test
    fun nextExercise_logsCurrent_andResetsFields() {
        var state = SessionLogic.start(SessionState(), listOf("A", "B"))
        state = SessionLogic.setWeight(state, "40")
        state = SessionLogic.setSet(state, 0, "10 / 40")
        state = SessionLogic.nextSet(state)

        val result = SessionLogic.nextExercise(state)

        assertFalse(result.finished)
        assertEquals(listOf(LogDto("A", "40", listOf("10 / 40"))), result.state.logs)
        assertEquals("B", result.state.current)
        assertEquals(emptyList<String>(), result.state.upcoming)
        assertEquals("", result.state.weight)
        assertEquals(listOf(""), result.state.sets)
        assertEquals(0, result.state.currentSet)
    }

    @Test
    fun nextExercise_onLast_finishesWithAllLogs() {
        var state = SessionLogic.start(SessionState(), listOf("A", "B"))
        state = SessionLogic.nextExercise(state).state
        val result = SessionLogic.nextExercise(state)

        assertTrue(result.finished)
        assertEquals(listOf("A", "B"), result.state.logs.map { it.name })
    }

    @Test
    fun finish_keepsPickedDay_clearsRest() {
        val running = SessionLogic.start(SessionState(pickDay = 3, pickDate = "2026-12-08"), listOf("A"))
        val done = SessionLogic.finish(SessionLogic.nextExercise(running).state)
        assertEquals(SessionState(pickDay = 3, pickDate = "2026-12-08"), done)
    }

    @Test
    fun pickFromYesterday_isReset() {
        val state = SessionState(pickDay = 2, pickDate = "2026-12-07")
        val fresh = SessionLogic.resetStalePick(state, "2026-12-08")
        assertNull(fresh.pickDay)
        assertEquals(5, SessionLogic.pickedDay(fresh, todayIndex = 5))
    }

    @Test
    fun pickFromToday_isKept() {
        val state = SessionLogic.pick(SessionState(), 2, "2026-12-08")
        assertSame(state, SessionLogic.resetStalePick(state, "2026-12-08"))
        assertEquals(2, SessionLogic.pickedDay(state, todayIndex = 5))
    }

    @Test
    fun upNext_reorderRemoveAdd() {
        var state = SessionState(active = true, current = "X", upcoming = listOf("A", "B", "C"))
        state = SessionLogic.moveUp(state, 2)
        assertEquals(listOf("A", "C", "B"), state.upcoming)
        state = SessionLogic.moveDown(state, 0)
        assertEquals(listOf("C", "A", "B"), state.upcoming)
        assertEquals(state, SessionLogic.moveUp(state, 0))
        assertEquals(state, SessionLogic.moveDown(state, 2))
        state = SessionLogic.remove(state, 1)
        assertEquals(listOf("C", "B"), state.upcoming)
        state = SessionLogic.addUpcoming(state, "  Plank ")
        assertEquals(listOf("C", "B", "Plank"), state.upcoming)
        assertSame(state, SessionLogic.addUpcoming(state, "   "))
    }
}
