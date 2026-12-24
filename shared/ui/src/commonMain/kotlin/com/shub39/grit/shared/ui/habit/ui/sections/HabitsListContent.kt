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
package com.shub39.grit.shared.ui.habit.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shub39.grit.core.habits.Habit
import com.shub39.grit.core.habits.HabitWithAnalytics
import com.shub39.grit.core.habits.isMeasurable
import com.shub39.grit.core.now
import com.shub39.grit.shared.ui.components.Empty
import com.shub39.grit.shared.ui.components.detachedItemShape
import com.shub39.grit.shared.ui.components.endItemShape
import com.shub39.grit.shared.ui.components.leadingItemShape
import com.shub39.grit.shared.ui.components.middleItemShape
import com.shub39.grit.shared.ui.components.pageContentPadding
import com.shub39.grit.shared.ui.habit.HabitFilter
import com.shub39.grit.shared.ui.habit.HabitState
import com.shub39.grit.shared.ui.habit.HabitsAction
import com.shub39.grit.shared.ui.habit.ui.component.HabitCard
import com.shub39.grit.shared.ui.habit.ui.component.HabitStatusDialog
import com.shub39.grit.shared.ui.habit.ui.component.HabitUpsertSheet
import grit.shared.ui.generated.resources.Res
import grit.shared.ui.generated.resources.drag_indicator
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.vectorResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

private data class AddMeasuredHabitStatus(val habit: Habit, val date: LocalDate, val value: Double)

@Composable
internal fun HabitsListContent(
    habits: List<HabitWithAnalytics>,
    state: HabitState,
    lazyListState: LazyListState,
    onAction: (HabitsAction) -> Unit,
    onNavigateToAnalytics: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val reorderableListState =
        rememberReorderableLazyListState(lazyListState) { from, to ->
            onAction(HabitsAction.OnTransientHabitReorder(from.index, to.index))
        }
    var showMeasuredHabitStatusAddDialog: AddMeasuredHabitStatus? by retain {
        mutableStateOf<AddMeasuredHabitStatus?>(null)
    }

    Column(modifier = modifier) {
        LazyColumn(
            state = lazyListState,
            contentPadding = pageContentPadding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            itemsIndexed(
                items = habits,
                key = { _, it -> it.habit.id },
                contentType = { _, _ -> "habit" },
            ) { index, habitWithAnalytics ->
                ReorderableItem(reorderableListState, key = habitWithAnalytics.habit.id) {
                    val completed = state.completedHabitIds.contains(habitWithAnalytics.habit.id)
                    val shape =
                        when {
                            habits.size == 1 || !completed -> detachedItemShape(radius = 28)
                            index == 0 -> leadingItemShape(topRadius = 28, bottomRadius = 8)
                            index == habits.size - 1 ->
                                endItemShape(bottomRadius = 28, topRadius = 8)
                            else -> middleItemShape(radius = 8)
                        }

                    HabitCard(
                        habitWithAnalytics = habitWithAnalytics,
                        completed = completed,
                        onInsertStatus = { habit, date, value ->
                            if (habitWithAnalytics.habit.isMeasurable()) {
                                showMeasuredHabitStatusAddDialog =
                                    AddMeasuredHabitStatus(habit, date, value)
                            } else onAction(HabitsAction.InsertStatus(habit, date))
                        },
                        onPrepareAnalytics = { onAction(HabitsAction.PrepareAnalytics(it)) },
                        startingDay = state.startingDay,
                        editState = state.editState,
                        onNavigateToAnalytics = onNavigateToAnalytics,
                        is24Hr = state.is24Hr,
                        reorderHandle = {
                            Icon(
                                imageVector = vectorResource(Res.drawable.drag_indicator),
                                contentDescription = "Drag Indicator",
                                modifier =
                                    Modifier.draggableHandle(
                                        onDragStopped = { onAction(HabitsAction.ReorderHabits) }
                                    ),
                            )
                        },
                        shape = shape,
                        compactView = state.compactHabitView,
                    )
                }
            }

            if (habits.isEmpty()) {
                item {
                    Empty(
                        modifier = Modifier.padding(top = 150.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }

    if (state.showHabitAddSheet) {
        HabitUpsertSheet(
            habit =
                Habit(
                    title = "",
                    description = "",
                    time = LocalDateTime.now(),
                    days = DayOfWeek.entries.toSet(),
                    index = state.habitsWithAnalytics.size,
                    reminder = false,
                    categoryId = (state.selectedFilter as? HabitFilter.Category)?.categoryId,
                ),
            categories = state.habitCategories,
            onDismissRequest = { onAction(HabitsAction.DismissAddHabitDialog) },
            onUpsertHabit = { onAction(HabitsAction.AddHabit(it)) },
            is24Hr = state.is24Hr,
        )
    }

    showMeasuredHabitStatusAddDialog?.let { measuredHabitStatus ->
        HabitStatusDialog(
            onDismissRequest = { showMeasuredHabitStatusAddDialog = null },
            habit = measuredHabitStatus.habit,
            value = measuredHabitStatus.value,
            onAddStatus = { value ->
                onAction(
                    HabitsAction.InsertMeasuredStatus(
                        habit = measuredHabitStatus.habit,
                        date = measuredHabitStatus.date,
                        value = value,
                    )
                )
            },
        )
    }
}
