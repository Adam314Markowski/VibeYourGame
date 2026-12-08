package com.byd.workout.ui.exercise

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.byd.workout.data.LogRepository
import com.byd.workout.data.PlanRepository
import com.byd.workout.data.SessionRepository
import com.byd.workout.data.SessionState
import com.byd.workout.util.dayIndexOf
import com.byd.workout.util.toIsoString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

class ExerciseViewModel(
    private val sessionRepository: SessionRepository,
    planRepository: PlanRepository,
    private val logRepository: LogRepository,
    private val appScope: CoroutineScope,
    today: LocalDate = LocalDate.now(),
) : ViewModel() {
    val todayIndex: Int = dayIndexOf(today)
    private val todayIso: String = today.toIsoString()

    var session by mutableStateOf<SessionState?>(null)
        private set

    val week: StateFlow<List<List<String>>?> =
        planRepository.observeWeek().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val suggestions: StateFlow<List<String>> =
        planRepository.observeSuggestions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var typingWrite: Job? = null
    private var dirty = false

    @Volatile
    private var latest: SessionState? = null

    init {
        viewModelScope.launch {
            val saved = writeMutex.withLock { sessionRepository.state.first() }
            val fresh = SessionLogic.resetStalePick(saved, todayIso)
            session = fresh
            if (fresh != saved) persistNow()
        }
    }

    fun pickedDay(state: SessionState): Int = SessionLogic.pickedDay(state, todayIndex)

    fun pickDay(day: Int) = edit { SessionLogic.pick(it, day, todayIso) }

    fun start() {
        val state = session ?: return
        val names = week.value?.getOrNull(pickedDay(state)).orEmpty()
        edit { SessionLogic.start(it, names) }
    }

    fun setWeight(text: String) = edit(typing = true) { SessionLogic.setWeight(it, text) }

    fun setSet(index: Int, text: String) = edit(typing = true) { SessionLogic.setSet(it, index, text) }

    fun selectSet(index: Int) = edit { SessionLogic.selectSet(it, index) }

    fun nextSet() = edit { SessionLogic.nextSet(it) }

    fun nextExercise() {
        val state = session ?: return
        val result = SessionLogic.nextExercise(state)
        if (result.finished) finishTraining(result.state) else edit { result.state }
    }

    fun moveUp(index: Int) = edit { SessionLogic.moveUp(it, index) }

    fun moveDown(index: Int) = edit { SessionLogic.moveDown(it, index) }

    fun remove(index: Int) = edit { SessionLogic.remove(it, index) }

    fun addUpcoming(name: String) = edit { SessionLogic.addUpcoming(it, name) }

    fun flush() {
        if (dirty) persistNow()
    }

    override fun onCleared() {
        flush()
    }

    private fun finishTraining(state: SessionState) {
        val logs = state.logs
        val reset = SessionLogic.finish(state)
        session = reset
        typingWrite?.cancel()
        dirty = false
        latest = reset
        appScope.launch {
            writeMutex.withLock {
                logRepository.append(LocalDate.now(), logs)
                val snapshot = latest ?: reset
                sessionRepository.update { snapshot }
            }
        }
    }

    private inline fun edit(typing: Boolean = false, transform: (SessionState) -> SessionState) {
        val current = session ?: return
        val next = transform(current)
        if (next == current) return
        session = next
        if (typing) persistSoon() else persistNow()
    }

    private fun persistSoon() {
        dirty = true
        typingWrite?.cancel()
        typingWrite = viewModelScope.launch {
            delay(TYPING_DEBOUNCE_MS)
            persistNow()
        }
    }

    private fun persistNow() {
        typingWrite?.cancel()
        dirty = false
        latest = session ?: return
        appScope.launch {
            writeMutex.withLock {
                val snapshot = latest ?: return@withLock
                sessionRepository.update { snapshot }
            }
        }
    }

    companion object {
        const val TYPING_DEBOUNCE_MS = 300L

        // shared between instances so reads wait for last write
        private val writeMutex = Mutex()
    }
}
