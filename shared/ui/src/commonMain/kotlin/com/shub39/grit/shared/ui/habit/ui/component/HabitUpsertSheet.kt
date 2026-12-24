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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.shub39.grit.core.habits.Habit
import com.shub39.grit.core.habits.HabitCategory
import com.shub39.grit.core.habits.isMeasurable
import com.shub39.grit.core.now
import com.shub39.grit.shared.ui.components.GritBottomSheet
import com.shub39.grit.shared.ui.components.GritTimePicker
import com.shub39.grit.shared.ui.theme.GritTheme
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import com.shub39.grit.shared.ui.theme.flexFontRounded
import grit.shared.ui.generated.resources.*
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

internal const val TITLE_STRING_LIMIT = 50
internal const val DESCRIPTION_STRING_LIMIT = 200
internal const val UNIT_STRING_LIMIT = 20
internal const val MAX_TARGET_VALUE = 999_999.0
internal const val MIN_TARGET_VALUE = 0.01

@Composable
expect fun HabitUpsertSheet(
    habit: Habit,
    categories: List<HabitCategory>,
    onDismissRequest: () -> Unit,
    onUpsertHabit: (Habit) -> Unit,
    is24Hr: Boolean,
    modifier: Modifier = Modifier,
    isEditSheet: Boolean = false,
)

@Composable
fun HabitUpsertSheetContent(
    modifier: Modifier = Modifier,
    newHabit: Habit,
    categories: List<HabitCategory>,
    updateHabit: (Habit) -> Unit,
    onDismissRequest: () -> Unit,
    onUpsertHabit: (Habit) -> Unit,
    is24Hr: Boolean,
    isEditSheet: Boolean = false,
    notificationPermission: Boolean,
    onRequestPermission: () -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    var timePickerDialog by rememberSaveable { mutableStateOf(false) }

    var currentHabitType by remember {
        mutableStateOf(if (newHabit.isMeasurable()) HabitType.MEASURE_ABLE else HabitType.YES_NO)
    }

    val titleTextFieldState =
        rememberTextFieldState(
            initialText = newHabit.title,
            initialSelection = TextRange(newHabit.title.length),
        )

    val descTextFieldState =
        rememberTextFieldState(
            initialText = newHabit.description,
            initialSelection = TextRange(newHabit.description.length),
        )

    val targetValueState =
        rememberTextFieldState(
            initialText = if (newHabit.targetValue <= 0.0) "" else newHabit.targetValue.toString(),
            initialSelection = TextRange(newHabit.targetValue.toString().length),
        )
    val targetUnitState =
        rememberTextFieldState(
            initialText = newHabit.targetUnit,
            initialSelection = TextRange(newHabit.targetUnit.length),
        )

    LaunchedEffect(Unit) {
        delay(400.milliseconds)
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    LaunchedEffect(currentHabitType) {
        if (currentHabitType == HabitType.YES_NO) {
            updateHabit(newHabit.copy(targetValue = 0.0, targetUnit = ""))
        }
    }

    GritBottomSheet(
        onDismissRequest = onDismissRequest,
        padding = 0.dp,
        modifier = modifier.imePadding(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier.size(50.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialShapes.Pill.toShape(),
                        ),
            ) {
                Icon(
                    imageVector =
                        vectorResource(if (isEditSheet) Res.drawable.edit else Res.drawable.add),
                    contentDescription = "Edit Habit",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Text(
                text =
                    stringResource(
                        if (isEditSheet) Res.string.edit_habit else Res.string.add_habit
                    ),
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = flexFontEmphasis()),
            )
        }

        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HabitTitleFields(
                titleTextFieldState = titleTextFieldState,
                descTextFieldState = descTextFieldState,
                isEditSheet = isEditSheet,
                focusRequester = focusRequester,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                HabitUpsertFields(
                    newHabit = newHabit,
                    categories = categories,
                    updateHabit = updateHabit,
                    isEditSheet = isEditSheet,
                    currentHabitType = currentHabitType,
                    onHabitTypeChange = { currentHabitType = it },
                    targetValueState = targetValueState,
                    targetUnitState = targetUnitState,
                )

                HabitReminderSection(
                    newHabit = newHabit,
                    updateHabit = updateHabit,
                    is24Hr = is24Hr,
                    notificationPermission = notificationPermission,
                    onRequestPermission = onRequestPermission,
                    onTimeClick = { timePickerDialog = true },
                )
            }

            Button(
                onClick = {
                    onUpsertHabit(
                        newHabit.copy(
                            title = titleTextFieldState.text.toString(),
                            description = descTextFieldState.text.toString(),
                            targetValue =
                                if (targetValueState.text.isNotBlank())
                                    targetValueState.text.toString().toDoubleOrNull() ?: 1.0
                                else 0.0,
                            targetUnit = targetUnitState.text.toString(),
                        )
                    )
                    onDismissRequest()
                },
                modifier =
                    Modifier.padding(bottom = 32.dp)
                        .height(ButtonDefaults.MediumContainerHeight)
                        .fillMaxWidth(),
                enabled =
                    descTextFieldState.text.length <= DESCRIPTION_STRING_LIMIT &&
                        titleTextFieldState.text.length <= TITLE_STRING_LIMIT &&
                        titleTextFieldState.text.isNotBlank() &&
                        (currentHabitType != HabitType.MEASURE_ABLE ||
                            (targetValueState.text.toString().toDoubleOrNull()?.let {
                                it in MIN_TARGET_VALUE..MAX_TARGET_VALUE
                            } ?: false &&
                                targetUnitState.text.isNotBlank() &&
                                targetUnitState.text.length <= UNIT_STRING_LIMIT)),
            ) {
                Text(
                    text =
                        stringResource(
                            if (isEditSheet) {
                                Res.string.save
                            } else {
                                Res.string.add_habit
                            }
                        ),
                    style =
                        ButtonDefaults.textStyleFor(ButtonDefaults.MediumContainerHeight)
                            .copy(fontFamily = flexFontRounded()),
                )
            }
        }

        if (timePickerDialog) {
            val timePickerState =
                rememberTimePickerState(
                    initialHour = newHabit.time.hour,
                    initialMinute = newHabit.time.minute,
                    is24Hour = is24Hr,
                )

            GritTimePicker(
                onDismissRequest = { timePickerDialog = false },
                state = timePickerState,
                onConfirm = {
                    updateHabit(
                        newHabit.copy(
                            time =
                                LocalDateTime(
                                    date = newHabit.time.date,
                                    time =
                                        LocalTime(
                                            minute = timePickerState.minute,
                                            hour = timePickerState.hour,
                                        ),
                                )
                        )
                    )
                    timePickerDialog = false
                },
            )
        }
    }
}

@Preview
@Composable
private fun Preview() {
    GritTheme {
        HabitUpsertSheet(
            habit =
                Habit(
                    id = 1,
                    title = "New Habit",
                    description = "A new Habit",
                    time = LocalDateTime.now(),
                    days = DayOfWeek.entries.toSet(),
                    index = 1,
                    reminder = false,
                ),
            categories = emptyList(),
            onDismissRequest = {},
            onUpsertHabit = {},
            is24Hr = true,
            isEditSheet = true,
        )
    }
}
