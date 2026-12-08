package com.byd.workout.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.byd.workout.data.PlanRepository
import com.byd.workout.ui.theme.BydTheme
import com.byd.workout.ui.theme.BydType

private val FieldShape = RoundedCornerShape(7.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseNameField(
    value: String,
    onValueChange: (String) -> Unit,
    suggestions: List<String>,
    onDone: () -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    inline: Boolean = false,
    focusRequester: FocusRequester? = null,
) {
    val colors = BydTheme.colors
    var focused by remember { mutableStateOf(false) }
    var dismissedFor by remember { mutableStateOf<String?>(null) }
    var selection by remember { mutableStateOf(TextRange(value.length)) }
    var composition by remember { mutableStateOf<TextRange?>(null) }

    val fieldValue = TextFieldValue(
        text = value,
        selection = TextRange(selection.start.coerceIn(0, value.length), selection.end.coerceIn(0, value.length)),
        composition = composition?.takeIf { it.max <= value.length },
    )
    val matches = remember(suggestions, value) {
        if (value.isBlank()) emptyList()
        else PlanRepository.filterSuggestions(suggestions, value).filterNot { it == value.trim() }
    }
    val expanded = focused && matches.isNotEmpty() && dismissedFor != value

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val borderColor = when {
        focused -> colors.accent
        !inline || pressed || hovered -> colors.line
        else -> Color.Transparent
    }
    val background = when {
        inline && focused -> colors.surface
        inline -> Color.Transparent
        else -> colors.surface2
    }
    val textStyle = if (inline) BydType.body.copy(fontWeight = FontWeight.SemiBold) else BydType.body.copy(fontSize = 13.sp)

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { open -> if (!open) dismissedFor = value },
        modifier = modifier,
    ) {
        BasicTextField(
            value = fieldValue,
            onValueChange = { new ->
                selection = new.selection
                composition = new.composition
                if (new.text != value) onValueChange(new.text)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryEditable)
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .onFocusChanged { focused = it.isFocused }
                .background(background, FieldShape)
                .border(1.dp, borderColor, FieldShape),
            textStyle = textStyle.copy(color = colors.ink),
            singleLine = true,
            cursorBrush = SolidColor(colors.accent),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            interactionSource = interaction,
            decorationBox = { inner ->
                Box(Modifier.padding(horizontal = if (inline) 6.dp else 7.dp, vertical = if (inline) 4.dp else 5.dp)) {
                    if (value.isEmpty()) {
                        Text(text = placeholder, style = textStyle, color = colors.muted.copy(alpha = 0.7f), maxLines = 1)
                    }
                    inner()
                }
            },
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { dismissedFor = value }) {
            matches.forEach { suggestion ->
                DropdownMenuItem(
                    text = { Text(text = suggestion, style = BydType.body, color = colors.ink) },
                    onClick = {
                        selection = TextRange(suggestion.length)
                        composition = null
                        dismissedFor = suggestion
                        onValueChange(suggestion)
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}
