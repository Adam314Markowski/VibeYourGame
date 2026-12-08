package com.byd.workout.ui.exercise

import com.byd.workout.data.LogDto
import com.byd.workout.data.SessionState

object SessionLogic {
    const val EMPTY_SET = "—"

    data class NextResult(val state: SessionState, val finished: Boolean)

    fun pickedDay(state: SessionState, todayIndex: Int): Int = state.pickDay?.takeIf { it in 0..6 } ?: todayIndex

    fun resetStalePick(state: SessionState, todayIso: String): SessionState =
        if (state.pickDate == todayIso || (state.pickDay == null && state.pickDate == null)) state
        else state.copy(pickDay = null, pickDate = null)

    fun pick(state: SessionState, day: Int, todayIso: String): SessionState =
        if (day !in 0..6) state else state.copy(pickDay = day, pickDate = todayIso)

    fun start(state: SessionState, names: List<String>): SessionState {
        if (state.active || names.isEmpty()) return state
        return state.copy(
            active = true,
            current = names.first(),
            upcoming = names.drop(1),
            logs = emptyList(),
            weight = "",
            sets = listOf(""),
            currentSet = 0,
        )
    }

    fun setWeight(state: SessionState, text: String): SessionState = state.copy(weight = text)

    fun setSet(state: SessionState, index: Int, text: String): SessionState {
        if (index !in state.sets.indices) return state
        return state.copy(sets = state.sets.toMutableList().also { it[index] = text })
    }

    fun selectSet(state: SessionState, index: Int): SessionState =
        if (index !in state.sets.indices) state else state.copy(currentSet = index)

    fun nextSet(state: SessionState): SessionState {
        if (!state.active) return state
        val sets = state.sets + ""
        return state.copy(sets = sets, currentSet = sets.lastIndex)
    }

    fun buildLog(name: String, weight: String, sets: List<String>): LogDto {
        var count = sets.size
        while (count > 1 && sets[count - 1].isBlank()) count--
        val logged = sets.take(count).map { it.trim().ifEmpty { EMPTY_SET } }.ifEmpty { listOf(EMPTY_SET) }
        return LogDto(name = name, weight = weight.trim(), sets = logged)
    }

    fun nextExercise(state: SessionState): NextResult {
        val name = state.current
        if (!state.active || name == null) return NextResult(state, finished = false)
        val withLog = state.copy(logs = state.logs + buildLog(name, state.weight, state.sets))
        if (withLog.upcoming.isEmpty()) return NextResult(withLog, finished = true)
        return NextResult(
            withLog.copy(
                current = withLog.upcoming.first(),
                upcoming = withLog.upcoming.drop(1),
                weight = "",
                sets = listOf(""),
                currentSet = 0,
            ),
            finished = false,
        )
    }

    fun finish(state: SessionState): SessionState = SessionState(pickDay = state.pickDay, pickDate = state.pickDate)

    fun moveUp(state: SessionState, index: Int): SessionState =
        state.copy(upcoming = state.upcoming.swapped(index, index - 1))

    fun moveDown(state: SessionState, index: Int): SessionState =
        state.copy(upcoming = state.upcoming.swapped(index, index + 1))

    fun remove(state: SessionState, index: Int): SessionState =
        state.copy(upcoming = state.upcoming.withoutIndex(index))

    fun addUpcoming(state: SessionState, name: String): SessionState {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return state
        return state.copy(upcoming = state.upcoming + trimmed)
    }
}
