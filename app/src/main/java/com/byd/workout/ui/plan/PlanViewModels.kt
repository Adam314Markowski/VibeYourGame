package com.byd.workout.ui.plan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.byd.workout.data.PlanRepository
import com.byd.workout.ui.exercise.swapped
import com.byd.workout.ui.exercise.withoutIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlanViewModel(planRepository: PlanRepository) : ViewModel() {
    val week: StateFlow<List<List<String>>?> =
        planRepository.observeWeek().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

data class PlanRow(val id: Long, val name: String)

class PlanEditViewModel(
    private val planRepository: PlanRepository,
    private val appScope: CoroutineScope,
    val dayIndex: Int,
) : ViewModel() {
    var rows by mutableStateOf<List<PlanRow>>(emptyList())
        private set

    var loaded by mutableStateOf(false)
        private set

    val suggestions: StateFlow<List<String>> =
        planRepository.observeSuggestions().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var nextId = 0L
    private var lastSaved: List<String>? = null

    init {
        viewModelScope.launch {
            val names = planRepository.observeWeek().first().getOrElse(dayIndex) { emptyList() }
            rows = names.map { PlanRow(nextId++, it) }
            lastSaved = names
            loaded = true
        }
    }

    fun rename(id: Long, name: String) {
        rows = rows.map { if (it.id == id) it.copy(name = name) else it }
    }

    fun moveUp(index: Int) {
        rows = rows.swapped(index, index - 1)
    }

    fun moveDown(index: Int) {
        rows = rows.swapped(index, index + 1)
    }

    fun remove(index: Int) {
        rows = rows.withoutIndex(index)
    }

    fun add(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || !loaded) return false
        rows = rows + PlanRow(nextId++, trimmed)
        return true
    }

    fun commit() {
        if (!loaded) return
        val names = cleanNames(rows.map { it.name })
        if (names == lastSaved) return
        lastSaved = names
        appScope.launch { planRepository.saveDay(dayIndex, names) }
    }

    companion object {
        fun cleanNames(names: List<String>): List<String> = names.map { it.trim() }.filter { it.isNotEmpty() }
    }
}
