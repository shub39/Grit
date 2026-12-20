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
package com.shub39.grit.screenshots

import com.shub39.grit.core.habits.Habit
import com.shub39.grit.core.habits.HabitCategory
import com.shub39.grit.core.habits.HabitRanking
import com.shub39.grit.core.habits.HabitStatus
import com.shub39.grit.core.habits.HabitWithAnalytics
import com.shub39.grit.core.habits.OverallAnalytics
import com.shub39.grit.core.habits.isCompletedToday
import com.shub39.grit.core.now
import com.shub39.grit.core.tasks.Category
import com.shub39.grit.core.tasks.SubTask
import com.shub39.grit.core.tasks.Task
import com.shub39.grit.core.tasks.TaskWithSubTasks
import com.shub39.grit.logic.habits.repository.calculateConsistency
import com.shub39.grit.logic.habits.repository.calculateMeasurableTargets
import com.shub39.grit.logic.habits.repository.countBestStreak
import com.shub39.grit.logic.habits.repository.countCurrentStreak
import com.shub39.grit.logic.habits.repository.prepareHeatMapData
import com.shub39.grit.logic.habits.repository.prepareLineChartData
import com.shub39.grit.logic.habits.repository.prepareMeasurableLineChartData
import com.shub39.grit.logic.habits.repository.prepareMeasurableWeekDayData
import com.shub39.grit.logic.habits.repository.prepareWeekDayFrequencyData
import com.shub39.grit.shared.ui.habit.HabitFilter
import com.shub39.grit.shared.ui.habit.HabitState
import com.shub39.grit.shared.ui.task.TaskState
import kotlin.random.Random
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Fixtures of the marketing frames: the demo habits and tasks, loaded from the JSON files next to
 * the code.
 *
 * The habit history is stored as a completion *rate* plus a seed rather than as a list of dates, so
 * a fixture stays a few lines long while still producing a natural looking heat map. Everything the
 * screens show on top of that — consistency, streaks, the weekly bars, the weekday breakdown, the
 * measurable targets — is derived with the app's own functions from
 * `com.shub39.grit.logic.habits.repository`, never typed by hand, so a frame can never show numbers
 * the app could not produce.
 */
object SampleData {

    private val habitsFile: HabitFile by lazy {
        json.decodeFromString(readResource(HABITS_RESOURCE))
    }

    private val tasksFile: TasksFile by lazy { json.decodeFromString(readResource(TASKS_RESOURCE)) }

    val habitCategories: List<HabitCategory> by lazy {
        habitsFile.categories.map { HabitCategory(it.id, it.name, it.index, it.color) }
    }

    /** Every demo habit with its logged history, keyed by the fixture key used in `frames.json`. */
    private val habitsWithStatuses: Map<String, Pair<Habit, List<HabitStatus>>> by lazy {
        habitsFile.habits.associate { fixture ->
            val habit = fixture.toHabit(categoryId = categoryId(fixture.category))
            fixture.key to (habit to fixture.toStatuses(habit))
        }
    }

    /** Habit ids are stable across renders, the analytics screens are addressed by fixture key. */
    fun habitId(key: String): Long = habit(key).id

    fun categoryId(name: String): Long? =
        habitCategories.firstOrNull { it.name.equals(name, ignoreCase = true) }?.id

    private fun habit(key: String): Habit =
        habitsWithStatuses[key]?.first ?: error("Unknown demo habit '$key', see sample_habits.json")

    /**
     * The state of the habits screens.
     *
     * @param analyticsHabit key of the habit the analytics screens are opened for.
     * @param analyticsCategory category the overall analytics page is filtered by, null for all.
     */
    fun habitState(analyticsHabit: String? = null, analyticsCategory: String? = null): HabitState {
        val all =
            habitsWithStatuses.values.map { (habit, statuses) -> habit.withAnalytics(statuses) }
        val today = LocalDate.now()

        return HabitState(
            habitsWithAnalytics = all,
            completedHabitIds =
                all.filter { it.habit.isCompletedToday(it.statuses.find { s -> s.date == today }) }
                    .map { it.habit.id }
                    .toSet(),
            overallAnalytics = overallAnalytics(analyticsCategory),
            analyticsHabitId = analyticsHabit?.let(::habitId),
            habitCategories = habitCategories,
            selectedFilter = HabitFilter.Today,
            analyticsCategoryId = analyticsCategory?.let(::categoryId),
            compactHabitView = true,
            is24Hr = false,
            startingDay = DayOfWeek.MONDAY,
        )
    }

    /** The state of the tasks screens. */
    fun taskState(): TaskState {
        val categories =
            tasksFile.categories
                .map { Category(it.id, it.name, it.index, it.color) }
                .sortedBy { it.index }
        val tasks =
            categories.associateWith { category ->
                tasksFile.tasks
                    .filter { it.category.equals(category.name, ignoreCase = true) }
                    .mapIndexed { index, fixture -> fixture.toTaskWithSubTasks(category, index) }
            }

        return TaskState(
            tasks = tasks,
            currentCategory = categories.firstOrNull(),
            completedTasks = emptyList(),
            is24Hour = false,
            reorderTasks = true,
        )
    }

    /**
     * Mirrors `HabitRepository.getHabitsWithAnalytics` for one habit: the same functions, the same
     * first day of the week, so the numbers match what the app would show for this history.
     */
    private fun Habit.withAnalytics(statuses: List<HabitStatus>): HabitWithAnalytics {
        val dates = statuses.map { it.date }

        return HabitWithAnalytics(
            habit = this,
            statuses = statuses,
            measurableTargets =
                calculateMeasurableTargets(
                    habit = this,
                    statuses = statuses,
                    firstDayOfWeek = FIRST_DAY,
                ),
            currentStreak = countCurrentStreak(dates = dates, eligibleWeekdays = days),
            bestStreak = countBestStreak(dates = dates, eligibleWeekdays = days),
            weeklyComparisonData =
                if (isMeasurable) {
                    prepareMeasurableLineChartData(firstDay = FIRST_DAY, habitStatuses = statuses)
                } else {
                    prepareLineChartData(firstDay = FIRST_DAY, habitStatuses = statuses)
                },
            weekDayFrequencyData =
                if (isMeasurable) {
                    prepareMeasurableWeekDayData(habitStatuses = statuses)
                } else {
                    prepareWeekDayFrequencyData(dates = dates)
                },
            startedDaysAgo = time.date.daysUntil(LocalDate.now()).toLong(),
            consistency = calculateConsistency(dates, days),
        )
    }

    /** Mirrors `HabitRepository.getOverallAnalytics`, optionally scoped to one category. */
    private fun overallAnalytics(category: String?): OverallAnalytics {
        val scoped =
            habitsWithStatuses.values.filter { (habit, _) ->
                category == null || habit.categoryId == categoryId(category)
            }

        val consistencies =
            scoped.map { (habit, statuses) ->
                habit.title to calculateConsistency(statuses.map { it.date }, habit.days)
            }
        val scopedStatuses = scoped.flatMap { it.second }

        return OverallAnalytics(
            heatMapData = prepareHeatMapData(scopedStatuses),
            weekDayFrequencyData = prepareWeekDayFrequencyData(scopedStatuses.map { it.date }),
            consistency =
                if (consistencies.isEmpty()) 0f
                else consistencies.map { it.second }.average().toFloat(),
            topHabits =
                consistencies
                    .filter { it.second > 0f }
                    .sortedByDescending { it.second }
                    .take(3)
                    .map { HabitRanking(it.first, it.second) },
        )
    }

    private val FIRST_DAY = DayOfWeek.MONDAY
    private const val HABITS_RESOURCE = "/sample_habits.json"
    private const val TASKS_RESOURCE = "/sample_tasks.json"
}

private val json = Json { ignoreUnknownKeys = true }

@Serializable
private data class HabitFile(val categories: List<CategoryFixture>, val habits: List<HabitFixture>)

@Serializable
private data class CategoryFixture(
    val id: Long,
    val name: String,
    val index: Int = 0,
    val color: String = "",
)

/**
 * One demo habit.
 *
 * @param startedDaysAgo how long ago the habit was created, drives "Started on" and the length of
 *   the calendar history.
 * @param historyDays how many days of history to generate, usually the same as [startedDaysAgo].
 * @param rate share of the days that are completed, `0.72` is a habit kept 72% of the time.
 * @param seed makes the generated history deterministic, two different seeds give two patterns.
 * @param currentStreak how many of the most recent days are forced to be completed, `0` also forces
 *   today to be *not* completed so the frame shows an open habit.
 */
@Serializable
private data class HabitFixture(
    val key: String,
    val title: String,
    val description: String = "",
    val time: String,
    val category: String,
    val days: List<String> = emptyList(),
    val targetValue: Double = 0.0,
    val targetUnit: String = "",
    val startedDaysAgo: Int,
    val historyDays: Int,
    val rate: Double,
    val seed: Int,
    val currentStreak: Int = 0,
)

@Serializable
private data class TasksFile(val categories: List<CategoryFixture>, val tasks: List<TaskFixture>)

@Serializable
private data class TaskFixture(
    val category: String,
    val title: String,
    val reminderInDays: Int? = null,
    val reminderAt: String? = null,
    val subTasks: List<SubTaskFixture> = emptyList(),
)

@Serializable
private data class SubTaskFixture(
    val title: String,
    val status: Boolean = false,
    val reminderInDays: Int? = null,
    val reminderAt: String? = null,
)

private fun HabitFixture.toHabit(categoryId: Long?): Habit {
    val today = LocalDate.now()

    return Habit(
        id = key.hashCode().toLong(),
        title = title,
        description = description,
        time = LocalDateTime(today.minus(startedDaysAgo, DateTimeUnit.DAY), time.toLocalTime()),
        days =
            if (days.isEmpty()) DayOfWeek.entries.toSet()
            else
                days
                    .mapNotNull { name ->
                        DayOfWeek.entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
                    }
                    .toSet(),
        index = 0,
        reminder = false,
        targetValue = targetValue,
        targetUnit = targetUnit,
        categoryId = categoryId,
    )
}

/**
 * Expands [HabitFixture.rate] into logged days, newest last: the last [HabitFixture.currentStreak]
 * days are always completed (so the list shows a live streak and today counts), the rest follow a
 * seeded random draw. Measurable habits log their target, exactly like
 * `HabitStatusHandler.complete`.
 */
private fun HabitFixture.toStatuses(habit: Habit): List<HabitStatus> {
    val today = LocalDate.now()
    val random = Random(seed)

    return (historyDays downTo 0).mapNotNull { daysAgo ->
        val completed =
            when {
                daysAgo < currentStreak -> true
                currentStreak == 0 && daysAgo == 0 -> false
                else -> random.nextDouble() < rate
            }

        if (!completed) null
        else
            HabitStatus(
                habitId = habit.id,
                date = today.minus(daysAgo, DateTimeUnit.DAY),
                value = if (habit.isMeasurable) habit.targetValue else 1.0,
            )
    }
}

private fun TaskFixture.toTaskWithSubTasks(category: Category, index: Int): TaskWithSubTasks {
    val task =
        Task(
            id = (category.id * 100 + index).toLong(),
            categoryId = category.id,
            title = title,
            index = index,
            status = false,
            reminder = reminder(),
        )

    return TaskWithSubTasks(
        task = task,
        subTasks =
            subTasks.mapIndexed { subIndex, fixture ->
                SubTask(
                    id = task.id * 10 + subIndex,
                    taskId = task.id,
                    title = fixture.title,
                    status = fixture.status,
                    index = subIndex,
                    reminder =
                        fixture.reminderInDays?.let { days ->
                            fixture.reminderAt?.toLocalTime()?.let { at ->
                                LocalDateTime(LocalDate.now().plus(days, DateTimeUnit.DAY), at)
                            }
                        },
                )
            },
    )
}

/** Reminders are relative to the render so a frame never shows a date in the past. */
private fun TaskFixture.reminder(): LocalDateTime? {
    val days = reminderInDays ?: return null
    val at = reminderAt?.toLocalTime() ?: return null

    return LocalDateTime(LocalDate.now().plus(days, DateTimeUnit.DAY), at)
}

private fun String.toLocalTime(): LocalTime {
    val (hour, minute) = split(":")
    return LocalTime(hour.toInt(), minute.toInt())
}
