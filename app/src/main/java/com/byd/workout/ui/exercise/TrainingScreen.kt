package com.byd.workout.ui.exercise

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byd.workout.R
import com.byd.workout.data.LogDto
import com.byd.workout.data.SessionState
import com.byd.workout.timer.TimerPanel
import com.byd.workout.ui.components.BydCard
import com.byd.workout.ui.components.EmptyText
import com.byd.workout.ui.components.Eyebrow
import com.byd.workout.ui.components.LogEntryCard
import com.byd.workout.ui.theme.BydShapes
import com.byd.workout.ui.theme.BydSpacing
import com.byd.workout.ui.theme.BydTheme
import com.byd.workout.ui.theme.BydType
import kotlinx.coroutines.launch

private val InputShape = RoundedCornerShape(7.dp)
private const val FRESH_LOG_FADE_MS = 1_200

@Composable
internal fun TrainingScreen(session: SessionState, suggestions: List<String>, viewModel: ExerciseViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = BydSpacing.screen, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(2f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CurrentExerciseCard(session, viewModel, Modifier.weight(1f).fillMaxWidth())
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ActionButton(
                    text = stringResource(R.string.training_next_set),
                    primary = true,
                    onClick = viewModel::nextSet,
                    modifier = Modifier.weight(1f).testTag("next-set"),
                )
                ActionButton(
                    text = stringResource(if (session.upcoming.isEmpty()) R.string.training_finish else R.string.training_next_exercise),
                    primary = false,
                    onClick = viewModel::nextExercise,
                    modifier = Modifier.weight(1f).testTag("next-exercise"),
                )
            }
        }
        Row(modifier = Modifier.weight(3f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(BydSpacing.gap)) {
            UpNextCard(session.upcoming, suggestions, viewModel, Modifier.weight(1f).fillMaxHeight())
            LogsCard(session.logs, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun CurrentExerciseCard(session: SessionState, viewModel: ExerciseViewModel, modifier: Modifier) {
    BydCard(
        modifier = modifier,
        shape = BydShapes.cardLarge,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(BydSpacing.gap),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = session.current.orEmpty(),
                style = BydType.exerciseName.copy(lineHeight = 26.sp),
                color = BydTheme.colors.ink,
                modifier = Modifier.weight(1f).testTag("exercise-name"),
            )
            WeightField(session.weight, viewModel::setWeight, Modifier.padding(top = 2.dp))
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SetList(session, viewModel, Modifier.weight(1f).fillMaxHeight())
            TimerPanel(Modifier.width(124.dp).fillMaxHeight())
        }
    }
}

@Composable
private fun WeightField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val colors = BydTheme.colors
    val label = stringResource(R.string.training_weight_a11y)
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Eyebrow(stringResource(R.string.training_weight))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .width(52.dp)
                .background(colors.surface2, InputShape)
                .border(1.dp, colors.line, InputShape)
                .semantics { contentDescription = label }
                .testTag("weight"),
            textStyle = BydType.chip.copy(fontSize = 16.sp, textAlign = TextAlign.End, color = colors.ink),
            singleLine = true,
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            decorationBox = { inner ->
                Box(Modifier.padding(horizontal = 6.dp, vertical = 3.dp), contentAlignment = Alignment.CenterEnd) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.training_weight_placeholder),
                            style = BydType.small,
                            color = colors.muted.copy(alpha = 0.7f),
                            maxLines = 1,
                        )
                    }
                    inner()
                }
            },
        )
        Text(text = stringResource(R.string.training_weight_unit), style = BydType.small, color = colors.muted)
    }
}

@Composable
private fun SetList(session: SessionState, viewModel: ExerciseViewModel, modifier: Modifier) {
    val listState = rememberLazyListState()
    val current = session.currentSet
    LaunchedEffect(current) {
        val info = listState.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.index == current }
        val fullyVisible = item != null && item.offset >= info.viewportStartOffset &&
            item.offset + item.size <= info.viewportEndOffset
        if (!fullyVisible) listState.animateScrollToItem(current)
    }
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(2.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        itemsIndexed(session.sets) { i, text ->
            SetRow(
                index = i,
                text = text,
                isCurrent = i == current,
                isDone = i < current,
                onTextChange = { viewModel.setSet(i, it) },
                onFocused = { viewModel.selectSet(i) },
            )
        }
    }
}

@Composable
private fun SetRow(
    index: Int,
    text: String,
    isCurrent: Boolean,
    isDone: Boolean,
    onTextChange: (String) -> Unit,
    onFocused: () -> Unit,
) {
    val colors = BydTheme.colors
    val shape = BydShapes.row
    val label = stringResource(R.string.training_set_a11y, index + 1)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { selected = isCurrent }
            .testTag("set-row-$index")
            .background(if (isCurrent) colors.accentSoft else Color.Transparent, shape)
            .border(1.5.dp, if (isCurrent) colors.accent else Color.Transparent, shape)
            .padding(horizontal = 5.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val circle = when {
            isCurrent -> colors.accent
            isDone -> colors.ok
            else -> colors.surface2
        }
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(circle, CircleShape)
                .border(1.dp, if (isCurrent || isDone) circle else colors.line, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = (index + 1).toString(),
                style = BydType.chip.copy(fontSize = 13.sp),
                color = if (isCurrent || isDone) colors.onAccent else colors.ink,
            )
        }
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { if (it.isFocused) onFocused() }
                .background(colors.surface, InputShape)
                .border(1.dp, colors.line, InputShape)
                .semantics { contentDescription = label }
                .testTag("set-field-$index"),
            textStyle = BydType.body.copy(color = colors.ink),
            singleLine = true,
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            decorationBox = { inner ->
                Box(Modifier.padding(horizontal = 7.dp, vertical = 4.dp)) {
                    if (text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.training_set_placeholder),
                            style = BydType.body,
                            color = colors.muted.copy(alpha = 0.7f),
                            maxLines = 1,
                        )
                    }
                    inner()
                }
            },
        )
    }
}

@Composable
private fun ActionButton(text: String, primary: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BydTheme.colors
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = BydShapes.button,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) colors.accent else colors.surface,
            contentColor = if (primary) colors.onAccent else colors.ink,
        ),
        border = if (primary) null else BorderStroke(1.dp, colors.line),
        contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
        Text(text = text, style = BydType.button.copy(fontSize = 15.sp), maxLines = 1)
    }
}

@Composable
private fun UpNextCard(upcoming: List<String>, suggestions: List<String>, viewModel: ExerciseViewModel, modifier: Modifier) {
    ListCard(
        title = stringResource(R.string.training_up_next),
        count = upcoming.size,
        modifier = modifier,
        footer = { AddExerciseRow(suggestions = suggestions, onAdd = viewModel::addUpcoming) },
    ) {
        if (upcoming.isEmpty()) {
            item { EmptyText(stringResource(R.string.training_nothing_queued)) }
        } else {
            itemsIndexed(upcoming) { i, name ->
                QueueRow(
                    index = i,
                    count = upcoming.size,
                    name = name,
                    onMoveUp = { viewModel.moveUp(i) },
                    onMoveDown = { viewModel.moveDown(i) },
                    onRemove = { viewModel.remove(i) },
                )
            }
        }
    }
}

@Composable
private fun LogsCard(logs: List<LogDto>, modifier: Modifier) {
    val colors = BydTheme.colors
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = logs.lastIndex.coerceAtLeast(0))
    val fresh = remember { Animatable(0f) }
    var seen by rememberSaveable { mutableIntStateOf(logs.size) }
    LaunchedEffect(logs.size) {
        if (logs.size > seen) {
            seen = logs.size
            fresh.snapTo(1f)
            launch { listState.animateScrollToItem(logs.lastIndex) }
            fresh.animateTo(0f, tween(FRESH_LOG_FADE_MS))
        } else {
            seen = logs.size
        }
    }
    ListCard(
        title = stringResource(R.string.training_logs),
        count = logs.size,
        modifier = modifier,
        listState = listState,
    ) {
        if (logs.isEmpty()) {
            item { EmptyText(stringResource(R.string.training_logs_empty)) }
        } else {
            itemsIndexed(logs) { i, entry ->
                val background = if (i == logs.lastIndex) lerp(colors.surface2, colors.accentSoft, fresh.value) else colors.surface2
                LogEntryCard(entry = entry, background = background)
            }
        }
    }
}
