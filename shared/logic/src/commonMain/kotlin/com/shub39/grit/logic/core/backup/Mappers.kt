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
package com.shub39.grit.logic.core.backup

import com.shub39.grit.core.habits.Habit
import com.shub39.grit.core.habits.HabitCategory
import com.shub39.grit.core.habits.HabitStatus
import com.shub39.grit.core.tasks.Category
import com.shub39.grit.core.tasks.SubTask
import com.shub39.grit.core.tasks.Task
import com.shub39.grit.logic.core.Converters
import kotlin.time.Instant
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.TransitionHandler
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

fun Habit.toHabitSchema(): HabitSchema {
    return HabitSchema(
        id = id,
        title = title,
        description = description,
        index = index,
        time =
            time
                .toInstant(
                    TimeZoneContext.System.currentTimeZone(),
                    TransitionHandler.USE_OFFSET_BEFORE,
                )
                .toEpochMilliseconds(),
        days = Converters.dayOfWeekToString(days),
        reminder = reminder,
        targetValue = targetValue,
        targetUnit = targetUnit,
        categoryId = categoryId,
    )
}

fun HabitSchema.toHabit(): Habit {
    return Habit(
        id = id,
        title = title,
        description = description,
        index = index,
        time =
            Instant.fromEpochMilliseconds(time)
                .toLocalDateTime(TimeZoneContext.System.currentTimeZone()),
        days = Converters.dayOfWeekFromString(days),
        reminder = reminder,
        targetValue = targetValue,
        targetUnit = targetUnit,
        categoryId = categoryId,
    )
}

fun HabitCategory.toHabitCategorySchema(): HabitCategorySchema {
    return HabitCategorySchema(id = id, name = name, index = index, color = color)
}

fun HabitCategorySchema.toHabitCategory(): HabitCategory {
    return HabitCategory(id = id, name = name, index = index, color = color)
}

fun HabitStatus.toHabitStatusSchema(): HabitStatusSchema {
    return HabitStatusSchema(
        id = id,
        habitId = habitId,
        date = Converters.dayToTimestamp(date),
        value = value,
    )
}

fun HabitStatusSchema.toHabitStatus(): HabitStatus {
    return HabitStatus(
        id = id,
        habitId = habitId,
        date = Converters.dayFromTimestamp(date),
        value = value,
    )
}

fun TaskSchema.toTask(): Task {
    return Task(
        id = id,
        categoryId = categoryId,
        title = title,
        status = status,
        index = index,
        reminder = reminder?.let { Converters.dateFromTimestamp(it) },
    )
}

fun Task.toTaskSchema(): TaskSchema {
    return TaskSchema(
        id = id,
        categoryId = categoryId,
        title = title,
        status = status,
        index = index,
        reminder = reminder?.let { Converters.dateToTimestamp(it) },
    )
}

fun CategorySchema.toCategory(): Category {
    return Category(id = id, name = name, index = index, color = color)
}

fun Category.toCategorySchema(): CategorySchema {
    return CategorySchema(id = id, name = name, index = index, color = color)
}

fun SubTask.toSubTaskSchema(): SubTaskSchema {
    return SubTaskSchema(
        id = id,
        taskId = taskId,
        title = title,
        index = index,
        status = status,
        reminder = reminder?.let { Converters.dateToTimestamp(it) },
    )
}

fun SubTaskSchema.toSubTask(): SubTask {
    return SubTask(
        id = id,
        taskId = taskId,
        title = title,
        index = index,
        status = status,
        reminder = reminder?.let { Converters.dateFromTimestamp(it) },
    )
}
