package com.byd.workout.ui.exercise

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.byd.workout.ui.bydViewModel

@Composable
fun ExerciseScreen() {
    val viewModel: ExerciseViewModel = bydViewModel { c ->
        ExerciseViewModel(c.sessionRepository, c.planRepository, c.logRepository, c.applicationScope)
    }
    val week by viewModel.week.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()

    // save typed sets when phone gets locked
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.flush() }

    val session = viewModel.session
    val plan = week
    when {
        session == null || plan == null -> Box(Modifier.fillMaxSize())
        session.active -> TrainingScreen(session, suggestions, viewModel)
        else -> StartScreen(
            pickedDay = viewModel.pickedDay(session),
            todayIndex = viewModel.todayIndex,
            week = plan,
            onPick = viewModel::pickDay,
            onStart = viewModel::start,
        )
    }
}
