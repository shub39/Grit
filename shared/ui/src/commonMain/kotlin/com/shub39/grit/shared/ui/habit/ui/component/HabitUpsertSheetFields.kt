/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.shub39.grit.shared.ui.habit.ui.component

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shub39.grit.core.habits.Habit
import com.shub39.grit.core.habits.HabitCategory
import com.shub39.grit.core.toFormattedString
import com.shub39.grit.shared.ui.components.ExpressiveSwitch
import com.shub39.grit.shared.ui.components.ListSelect
import com.shub39.grit.shared.ui.components.detachedItemShape
import com.shub39.grit.shared.ui.components.endItemShape
import com.shub39.grit.shared.ui.components.leadingItemShape
import com.shub39.grit.shared.ui.components.listItemColors
import com.shub39.grit.shared.ui.components.middleItemShape
import com.shub39.grit.shared.ui.theme.flexFontRounded
import grit.shared.ui.generated.resources.*
import kotlinx.datetime.DayOfWeek
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

internal enum class HabitType {
    YES_NO,
    MEASURE_ABLE,
}

private fun HabitType.toStringRes(): StringResource =
    when (this) {
        HabitType.YES_NO -> Res.string.yes_or_no
        HabitType.MEASURE_ABLE -> Res.string.measure_able
    }

@Composable
internal fun HabitTitleFields(
    titleTextFieldState: TextFieldState,
    descTextFieldState: TextFieldState,
    isEditSheet: Boolean,
    focusRequester: FocusRequester,
) {
    Column {
        OutlinedTextField(
            state = titleTextFieldState,
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions =
                KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                ),
            label = {
                if (titleTextFieldState.text.length <= TITLE_STRING_LIMIT) {
                    Text(
                        text =
                            stringResource(
                                if (isEditSheet) Res.string.update_title else Res.string.title
                            )
                    )
                } else {
                    Text(text = stringResource(Res.string.too_long))
                }
            },
            isError = titleTextFieldState.text.length > TITLE_STRING_LIMIT,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
        )

        OutlinedTextField(
            state = descTextFieldState,
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions =
                KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
            modifier = Modifier.fillMaxWidth(),
            label = {
                if (descTextFieldState.text.length <= DESCRIPTION_STRING_LIMIT) {
                    Text(
                        text =
                            stringResource(
                                if (isEditSheet) Res.string.update_description
                                else Res.string.description
                            )
                    )
                } else {
                    Text(text = stringResource(Res.string.too_long))
                }
            },
            isError = descTextFieldState.text.length > DESCRIPTION_STRING_LIMIT,
        )
    }
}

@Composable
internal fun HabitUpsertFields(
    newHabit: Habit,
    categories: List<HabitCategory>,
    updateHabit: (Habit) -> Unit,
    isEditSheet: Boolean,
    currentHabitType: HabitType,
    onHabitTypeChange: (HabitType) -> Unit,
    targetValueState: TextFieldState,
    targetUnitState: TextFieldState,
) {
    Card(
        shape = if (newHabit.days.isEmpty()) detachedItemShape() else leadingItemShape(),
        modifier = Modifier.animateContentSize(),
        colors =
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = stringResource(Res.string.select_days))

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
            ) {
                DayOfWeek.entries.forEach { dayOfWeek ->
                    FilledTonalToggleButton(
                        checked = newHabit.days.contains(dayOfWeek),
                        onCheckedChange = {
                            updateHabit(
                                newHabit.copy(
                                    days =
                                        if (it) {
                                            newHabit.days + dayOfWeek
                                        } else {
                                            newHabit.days - dayOfWeek
                                        }
                                )
                            )
                        },
                        enabled = !(newHabit.days.size == 1 && newHabit.days.contains(dayOfWeek)),
                        modifier = Modifier.weight(1f),
                        content = { Text(text = dayOfWeek.name.take(1)) },
                    )
                }
            }
        }
    }

    if (!isEditSheet) {
        Card(
            shape = middleItemShape(),
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
        ) {
            ListSelect(
                title = stringResource(Res.string.habit_type),
                options = HabitType.entries.toList(),
                selected = currentHabitType,
                onSelectedChange = { onHabitTypeChange(it) },
                labelProvider = { Text(text = stringResource(it.toStringRes())) },
                modifier = Modifier.padding(16.dp),
            )
        }
    }

    if (categories.isNotEmpty()) {
        Card(
            shape = middleItemShape(),
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
        ) {
            ListSelect(
                title = stringResource(Res.string.category),
                options = listOf<Long?>(null) + categories.map { it.id },
                selected = newHabit.categoryId,
                onSelectedChange = { updateHabit(newHabit.copy(categoryId = it)) },
                labelProvider = { id ->
                    Text(
                        text =
                            categories.find { it.id == id }?.name
                                ?: stringResource(Res.string.no_category)
                    )
                },
                modifier = Modifier.padding(16.dp),
            )
        }
    }

    if (currentHabitType == HabitType.MEASURE_ABLE) {
        Card(
            shape = middleItemShape(),
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    state = targetValueState,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions =
                        KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next,
                            keyboardType = KeyboardType.Number,
                        ),
                    label = { Text(text = stringResource(Res.string.target_value)) },
                    placeholder = { Text(text = "10") },
                    modifier = Modifier.weight(1f),
                    isError =
                        targetValueState.text.isNotBlank() &&
                            (targetValueState.text.toString().toDoubleOrNull()?.let {
                                it !in MIN_TARGET_VALUE..MAX_TARGET_VALUE
                            } ?: true),
                )

                OutlinedTextField(
                    state = targetUnitState,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    shape = MaterialTheme.shapes.medium,
                    keyboardOptions =
                        KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done,
                            keyboardType = KeyboardType.Text,
                        ),
                    label = {
                        if (targetUnitState.text.length <= UNIT_STRING_LIMIT) {
                            Text(text = stringResource(Res.string.target_unit))
                        } else {
                            Text(text = stringResource(Res.string.too_long))
                        }
                    },
                    placeholder = { Text(text = "Hours") },
                    modifier = Modifier.weight(1f),
                    isError = targetUnitState.text.length > UNIT_STRING_LIMIT,
                )
            }
        }
    }
}

@Composable
internal fun HabitReminderSection(
    newHabit: Habit,
    updateHabit: (Habit) -> Unit,
    is24Hr: Boolean,
    notificationPermission: Boolean,
    onRequestPermission: () -> Unit,
    onTimeClick: () -> Unit,
) {
    ListItem(
        colors = listItemColors(),
        modifier = Modifier.clip(if (newHabit.reminder) middleItemShape() else endItemShape()),
        content = { Text(text = stringResource(Res.string.add_reminder)) },
        supportingContent = {
            Text(
                text = stringResource(Res.string.add_reminder_desc),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )
        },
        leadingContent = {
            Icon(
                imageVector = vectorResource(Res.drawable.alarm),
                contentDescription = "Alarm Icon",
            )
        },
        trailingContent = {
            ExpressiveSwitch(
                checked = newHabit.reminder,
                onCheckedChange = { checked ->
                    if (checked) {
                        if (notificationPermission) {
                            updateHabit(newHabit.copy(reminder = true))
                        } else {
                            onRequestPermission()
                        }
                    } else {
                        updateHabit(newHabit.copy(reminder = false))
                    }
                },
            )
        },
    )

    if (newHabit.reminder) {
        ListItem(
            colors = listItemColors(),
            modifier = Modifier.clip(endItemShape()),
            content = {
                Text(
                    text = newHabit.time.time.toFormattedString(is24Hr = is24Hr),
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = flexFontRounded()),
                )
            },
            trailingContent = {
                FilledTonalIconButton(onClick = onTimeClick) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.edit),
                        contentDescription = "Pick Time",
                    )
                }
            },
        )
    }
}
