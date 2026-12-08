package com.byd.workout.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byd.workout.R
import com.byd.workout.ui.components.BydCard
import com.byd.workout.ui.components.ExerciseNameField
import com.byd.workout.ui.components.SectionHeader
import com.byd.workout.ui.theme.BydShapes
import com.byd.workout.ui.theme.BydTheme
import com.byd.workout.ui.theme.BydType

private val IconButtonShape = RoundedCornerShape(6.dp)
private val AddButtonShape = RoundedCornerShape(7.dp)

@Composable
fun ListCard(
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    footer: @Composable () -> Unit = {},
    content: LazyListScope.() -> Unit,
) {
    BydCard(modifier = modifier, contentPadding = PaddingValues(0.dp)) {
        SectionHeader(title, count, Modifier.padding(start = 10.dp, end = 10.dp, top = 9.dp))
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(start = 7.dp, end = 7.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            content = content,
        )
        footer()
    }
}

@Composable
fun ReorderableRow(
    index: Int,
    count: Int,
    itemName: String,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    startPadding: Int = 9,
    name: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(BydTheme.colors.surface2, BydShapes.row)
            .padding(start = startPadding.dp, end = 3.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        name()
        Row {
            RowIconButton(Icons.Outlined.KeyboardArrowUp, stringResource(R.string.list_move_up), enabled = index > 0, onClick = onMoveUp)
            RowIconButton(Icons.Outlined.KeyboardArrowDown, stringResource(R.string.list_move_down), enabled = index < count - 1, onClick = onMoveDown)
            RowIconButton(Icons.Outlined.Close, stringResource(R.string.list_remove, itemName), enabled = true, danger = true, onClick = onRemove)
        }
    }
}

@Composable
fun QueueRow(index: Int, count: Int, name: String, onMoveUp: () -> Unit, onMoveDown: () -> Unit, onRemove: () -> Unit) {
    ReorderableRow(index, count, name, onMoveUp, onMoveDown, onRemove) {
        Text(text = name, style = BydType.rowName, color = BydTheme.colors.ink, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RowIconButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    danger: Boolean = false,
) {
    val colors = BydTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(IconButtonShape)
            .background(if (pressed) colors.surface else colors.surface2.copy(alpha = 0f))
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .alpha(if (enabled) 1f else 0.3f),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = when {
                pressed && danger -> colors.danger
                pressed -> colors.ink
                else -> colors.muted
            },
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
fun AddExerciseRow(
    suggestions: List<String>,
    onAdd: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BydTheme.colors
    var text by rememberSaveable { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val submit = {
        val name = text.trim()
        if (name.isEmpty()) {
            focusRequester.requestFocus()
        } else {
            onAdd(name)
            text = ""
        }
    }
    val placeholder = stringResource(R.string.list_add_exercise)
    HorizontalDivider(thickness = 1.dp, color = colors.line)
    Row(
        modifier = modifier.fillMaxWidth().padding(7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        ExerciseNameField(
            value = text,
            onValueChange = { text = it },
            suggestions = suggestions,
            onDone = submit,
            placeholder = placeholder,
            modifier = Modifier.weight(1f),
            focusRequester = focusRequester,
        )
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(AddButtonShape)
                .background(colors.accent)
                .clickable(role = Role.Button, onClickLabel = placeholder, onClick = submit),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "+", style = BydType.body.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold), color = colors.onAccent)
        }
    }
}
