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
package com.shub39.grit.shared.ui.habit

import com.shub39.grit.core.habits.Habit
import com.shub39.grit.core.habits.HabitCategory
import kotlinx.datetime.LocalDate

sealed interface HabitsAction {
    data class OnToggleCompactView(val pref: Boolean) : HabitsAction

    data class OnToggleEditState(val pref: Boolean) : HabitsAction

    data class OnTransientHabitReorder(val from: Int, val to: Int) : HabitsAction

    data object DismissAddHabitDialog : HabitsAction

    data object OnAddHabitClicked : HabitsAction

    data class PrepareAnalytics(val habit: Habit?) : HabitsAction

    data class AddHabit(val habit: Habit) : HabitsAction

    data class DeleteHabit(val habit: Habit) : HabitsAction

    data class InsertStatus(val habit: Habit, val date: LocalDate) : HabitsAction

    data class InsertMeasuredStatus(val habit: Habit, val date: LocalDate, val value: Double) :
        HabitsAction

    data class UpdateHabit(val habit: Habit) : HabitsAction

    data object ReorderHabits : HabitsAction

    data class FetchCompletedHabitsForDate(val date: LocalDate?) : HabitsAction

    data class ChangeFilter(val filter: HabitFilter) : HabitsAction

    data class AddHabitCategory(val category: HabitCategory) : HabitsAction

    data class DeleteHabitCategory(val category: HabitCategory) : HabitsAction

    data class ReorderHabitCategories(val mapping: List<Pair<Int, HabitCategory>>) : HabitsAction

    data class ChangeAnalyticsCategory(val categoryId: Long?) : HabitsAction
}
