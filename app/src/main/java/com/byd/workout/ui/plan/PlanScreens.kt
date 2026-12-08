package com.byd.workout.ui.plan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.byd.workout.R
import com.byd.workout.ui.bydViewModel
import com.byd.workout.ui.components.EmptyText
import com.byd.workout.ui.components.ExerciseNameField
import com.byd.workout.ui.components.Eyebrow
import com.byd.workout.ui.components.ScreenTitle
import com.byd.workout.ui.components.SmallOutlinedButton
import com.byd.workout.ui.exercise.AddExerciseRow
import com.byd.workout.ui.exercise.ListCard
import com.byd.workout.ui.exercise.ReorderableRow
import com.byd.workout.ui.exercise.fullDayName
import com.byd.workout.ui.theme.BydSpacing
import com.byd.workout.ui.theme.BydTheme
import com.byd.workout.ui.theme.BydType
import com.byd.workout.util.todayIndex

private val DayRowShape = RoundedCornerShape(14.dp)

@Composable
fun PlanScreen(onEditDay: (dayIndex: Int) -> Unit) {
    val viewModel: PlanViewModel = bydViewModel { c -> PlanViewModel(c.planRepository) }
    val week by viewModel.week.collectAsStateWithLifecycle()
    val today = remember { todayIndex() }
    val labels = stringArrayResource(R.array.weekday_plan)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = BydSpacing.screen, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(BydSpacing.gap),
    ) {
        ScreenTitle(stringResource(R.string.tab_plan), Modifier.padding(bottom = 4.dp))
        val plan = week ?: return@Column
        for (day in 0..6) {
            DayRow(
                label = labels.getOrElse(day) { "" },
                names = plan.getOrNull(day).orEmpty(),
                isToday = day == today,
                onEdit = { onEditDay(day) },
                modifier = Modifier.testTag("plan-day-$day"),
            )
        }
    }
}

@Composable
private fun DayRow(label: String, names: List<String>, isToday: Boolean, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    val colors = BydTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.surface, DayRowShape)
            .border(1.dp, if (isToday) colors.accent else colors.line, DayRowShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(text = label, style = BydType.calendarMonth, color = colors.ink, modifier = Modifier.width(44.dp))
        if (names.isEmpty()) {
            Text(
                text = stringResource(R.string.plan_rest_day),
                style = BydType.rowName.copy(fontWeight = FontWeight.Normal),
                color = colors.muted,
                modifier = Modifier.weight(1f),
            )
        } else {
            Text(
                text = names.joinToString(" · "),
                style = BydType.rowName.copy(fontWeight = FontWeight.Medium, lineHeight = 18.sp),
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
        }
        SmallOutlinedButton(text = stringResource(R.string.plan_edit), onClick = onEdit)
    }
}

@Composable
fun PlanEditScreen(dayIndex: Int, onClose: () -> Unit) {
    val day = dayIndex.coerceIn(0, 6)
    val viewModel: PlanEditViewModel = bydViewModel(key = "plan-edit-$day") { c ->
        PlanEditViewModel(c.planRepository, c.applicationScope, day)
    }
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val colors = BydTheme.colors

    var closing by remember { mutableStateOf(false) }
    val commitAndClose = {
        if (!closing) {
            closing = true
            viewModel.commit()
            onClose()
        }
    }
    BackHandler { commitAndClose() }
    DisposableEffect(viewModel) { onDispose { viewModel.commit() } }

    val rows = viewModel.rows
    val listState = rememberLazyListState()
    var addedTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(addedTick) {
        if (addedTick > 0 && rows.isNotEmpty()) listState.animateScrollToItem(rows.lastIndex)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = BydSpacing.screen, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(BydSpacing.gap)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = commitAndClose)
                    .testTag("plan-edit-back"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.plan_back),
                    tint = colors.ink,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Eyebrow(stringResource(if (day == todayIndex()) R.string.plan_edit_eyebrow_today else R.string.plan_edit_eyebrow))
                Text(text = fullDayName(day), style = BydType.sheetTitle.copy(lineHeight = 24.sp), color = colors.ink)
            }
            SmallOutlinedButton(
                text = stringResource(R.string.plan_done),
                onClick = commitAndClose,
                accent = true,
                modifier = Modifier.testTag("plan-edit-done"),
            )
        }

        ListCard(
            title = stringResource(R.string.exercise_section),
            count = rows.size,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            listState = listState,
            footer = {
                AddExerciseRow(
                    suggestions = suggestions,
                    onAdd = { name -> if (viewModel.add(name)) addedTick++ },
                )
            },
        ) {
            if (viewModel.loaded && rows.isEmpty()) {
                item { EmptyText(stringResource(R.string.plan_editor_rest_day)) }
            }
            itemsIndexed(rows, key = { _, row -> row.id }) { i, row ->
                ReorderableRow(
                    index = i,
                    count = rows.size,
                    itemName = row.name,
                    onMoveUp = { viewModel.moveUp(i) },
                    onMoveDown = { viewModel.moveDown(i) },
                    onRemove = { viewModel.remove(i) },
                    startPadding = 3,
                ) {
                    ExerciseNameField(
                        value = row.name,
                        onValueChange = { viewModel.rename(row.id, it) },
                        suggestions = suggestions,
                        onDone = { focusManager.clearFocus() },
                        placeholder = "",
                        modifier = Modifier.weight(1f),
                        inline = true,
                    )
                }
            }
        }
    }
}
