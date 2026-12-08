package com.byd.workout.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byd.workout.R
import com.byd.workout.ui.components.BydCard
import com.byd.workout.ui.components.EmptyText
import com.byd.workout.ui.components.Eyebrow
import com.byd.workout.ui.components.SectionHeader
import com.byd.workout.ui.theme.BydShapes
import com.byd.workout.ui.theme.BydSpacing
import com.byd.workout.ui.theme.BydTheme
import com.byd.workout.ui.theme.BydType

@Composable
internal fun StartScreen(
    pickedDay: Int,
    todayIndex: Int,
    week: List<List<String>>,
    onPick: (Int) -> Unit,
    onStart: () -> Unit,
) {
    val colors = BydTheme.colors
    val names = week.getOrNull(pickedDay).orEmpty()
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = BydSpacing.screen, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Eyebrow(stringResource(if (pickedDay == todayIndex) R.string.start_eyebrow_today else R.string.start_eyebrow))
            Text(text = fullDayName(pickedDay), style = BydType.startDay.copy(lineHeight = 34.sp), color = colors.ink)
        }

        DayPicker(pickedDay, todayIndex, week, onPick)

        BydCard(modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(0.dp)) {
            SectionHeader(stringResource(R.string.exercise_section), names.size, Modifier.padding(start = 10.dp, end = 10.dp, top = 9.dp))
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 7.dp, end = 7.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (names.isEmpty()) {
                    item { EmptyText(stringResource(R.string.start_rest_day)) }
                } else {
                    itemsIndexed(names) { i, name -> NumberedRow(i + 1, name) }
                }
            }
        }

        StartButton(enabled = names.isNotEmpty(), onClick = onStart)
    }
}

@Composable
private fun DayPicker(pickedDay: Int, todayIndex: Int, week: List<List<String>>, onPick: (Int) -> Unit) {
    val colors = BydTheme.colors
    val labels = stringArrayResource(R.array.weekday_short)
    val restDay = stringResource(R.string.start_rest_day_a11y)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (day in 0..6) {
            val selected = day == pickedDay
            val rest = week.getOrNull(day).isNullOrEmpty()
            val dayName = fullDayName(day)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(BydShapes.button)
                    .background(if (selected) colors.accent else colors.surface)
                    .border(1.dp, if (selected) colors.accent else colors.line, BydShapes.button)
                    .clickable(role = Role.Tab) { onPick(day) }
                    .semantics {
                        this.selected = selected
                        contentDescription = if (rest) "$dayName$restDay" else dayName
                    }
                    .testTag("day-chip-$day"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = labels.getOrElse(day) { "" },
                    style = BydType.chip,
                    color = when {
                        selected -> colors.onAccent
                        rest -> colors.muted
                        else -> colors.ink
                    },
                )
                if (day == todayIndex) {
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 5.dp)
                            .size(5.dp)
                            .background(if (selected) colors.onAccent else colors.accent, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun NumberedRow(number: Int, name: String) {
    val colors = BydTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface2, BydShapes.row)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(text = number.toString(), style = BydType.chip.copy(fontSize = 14.sp), color = colors.muted, modifier = Modifier.widthIn(min = 14.dp))
        Text(text = name, style = BydType.rowName.copy(fontSize = 14.sp), color = colors.ink, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StartButton(enabled: Boolean, onClick: () -> Unit) {
    val colors = BydTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(BydShapes.startButton)
            .background(colors.accent)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .testTag("start-button"),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = stringResource(R.string.start_button), style = BydType.startButton, color = colors.onAccent)
    }
}
