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
package com.shub39.grit.logic.habits.repository

import com.shub39.grit.core.habits.Habit
import com.shub39.grit.core.habits.HabitCategory
import com.shub39.grit.core.habits.HabitRanking
import com.shub39.grit.core.habits.HabitRepo
import com.shub39.grit.core.habits.HabitStatus
import com.shub39.grit.core.habits.HabitWithAnalytics
import com.shub39.grit.core.habits.OverallAnalytics
import com.shub39.grit.core.habits.isCompletedToday
import com.shub39.grit.core.habits.isMeasurable
import com.shub39.grit.core.interfaces.AppNotificationManager
import com.shub39.grit.core.interfaces.SettingsDatastore
import com.shub39.grit.core.now
import com.shub39.grit.logic.habits.database.HabitCategoryDao
import com.shub39.grit.logic.habits.database.HabitStatusDao
import com.shub39.grit.logic.habits.database.HabitsDao
import com.shub39.grit.logic.habits.toHabit
import com.shub39.grit.logic.habits.toHabitCategory
import com.shub39.grit.logic.habits.toHabitCategoryEntity
import com.shub39.grit.logic.habits.toHabitEntity
import com.shub39.grit.logic.habits.toHabitStatus
import com.shub39.grit.logic.habits.toHabitStatusEntity
import kotlin.collections.sortedBy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import org.koin.core.annotation.Single

@Single(binds = [HabitRepo::class])
class HabitRepository(
    private val habitDao: HabitsDao,
    private val habitStatusDao: HabitStatusDao,
    private val categoryDao: HabitCategoryDao,
    private val datastore: SettingsDatastore,
    private val notificationManager: AppNotificationManager,
) : HabitRepo {

    private val habits =
        habitDao
            .getAllHabitsFlow()
            .map { habits -> habits.map { it.toHabit() }.sortedBy { it.index } }
            .flowOn(Dispatchers.IO)

    private val habitStatuses =
        habitStatusDao
            .getAllHabitStatuses()
            .map { habitStatuses -> habitStatuses.map { it.toHabitStatus() } }
            .flowOn(Dispatchers.IO)

    private val habitCategories =
        categoryDao
            .getCategoriesFlow()
            .map { categories -> categories.map { it.toHabitCategory() }.sortedBy { it.index } }
            .flowOn(Dispatchers.IO)

    private val firstDayOfWeek = MutableStateFlow(DayOfWeek.MONDAY)

    init {
        CoroutineScope(Dispatchers.IO).launch {
            datastore.getStartOfTheWeekPref().onEach { firstDayOfWeek.update { it } }.launchIn(this)
        }
    }

    override suspend fun upsertHabit(habit: Habit): Long {
        return if (habit.id == 0L) {
            habitDao.upsertHabit(habit.toHabitEntity())
        } else {
            val _ = habitDao.upsertHabit(habit.toHabitEntity())
            habit.id
        }
    }

    override suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteHabit(habitId)
    }

    override suspend fun getHabits(): List<Habit> {
        return habitDao.getAllHabits().map { it.toHabit() }
    }

    override suspend fun getHabitById(id: Long): Habit? {
        return habitDao.getHabitById(id)?.toHabit()
    }

    override suspend fun getHabitStatuses(): List<HabitStatus> {
        return habitStatusDao.getHabitStatuses().map { it.toHabitStatus() }
    }

    override fun getHabitsWithAnalytics(): Flow<List<HabitWithAnalytics>> {
        return habits
            .combine(habitStatuses) { habitsFlow, habitStatusesFlow ->
                habitsFlow.map { habit ->
                    val habitStatusesForHabit = habitStatusesFlow.filter { it.habitId == habit.id }
                    val dates = habitStatusesForHabit.map { it.date }

                    HabitWithAnalytics(
                        habit = habit,
                        statuses = habitStatusesForHabit,
                        measurableTargets =
                            calculateMeasurableTargets(
                                habit = habit,
                                statuses = habitStatusesForHabit,
                                firstDayOfWeek = firstDayOfWeek.value,
                            ),
                        currentStreak =
                            countCurrentStreak(dates = dates, eligibleWeekdays = habit.days),
                        bestStreak = countBestStreak(dates = dates, eligibleWeekdays = habit.days),
                        weeklyComparisonData =
                            if (habit.isMeasurable()) {
                                prepareMeasurableLineChartData(
                                    firstDay = firstDayOfWeek.value,
                                    habitStatuses = habitStatusesForHabit,
                                )
                            } else {
                                prepareLineChartData(
                                    firstDay = firstDayOfWeek.value,
                                    habitStatuses = habitStatusesForHabit,
                                )
                            },
                        weekDayFrequencyData =
                            if (habit.isMeasurable()) {
                                prepareMeasurableWeekDayData(habitStatuses = habitStatusesForHabit)
                            } else {
                                prepareWeekDayFrequencyData(dates = dates)
                            },
                        startedDaysAgo = habit.time.date.daysUntil(LocalDate.now()).toLong(),
                        consistency = calculateConsistency(dates, habit.days),
                    )
                }
            }
            .flowOn(Dispatchers.Default)
    }

    override fun getCompletedHabitIds(): Flow<Set<Long>> {
        return habits
            .combine(habitStatuses) { habitsFlow, statusFlow ->
                habitsFlow
                    .filter { habit ->
                        val statusForToday =
                            statusFlow.firstOrNull {
                                it.habitId == habit.id && it.date == LocalDate.now()
                            }
                        statusForToday.isCompletedToday()
                    }
                    .map { it.id }
                    .toSet()
            }
            .flowOn(Dispatchers.Default)
    }

    override fun getOverallAnalytics(categoryId: Long?): Flow<OverallAnalytics> {
        return habits
            .combine(habitStatuses) { habitsFlow, habitStatusesFlow ->
                val scopedHabits =
                    if (categoryId == null) habitsFlow
                    else habitsFlow.filter { it.categoryId == categoryId }
                val scopedStatuses =
                    habitStatusesFlow.filter { status ->
                        scopedHabits.any { it.id == status.habitId }
                    }

                val habitConsistencies =
                    scopedHabits.map { habit ->
                        val dates = scopedStatuses.filter { it.habitId == habit.id }.map { it.date }
                        habit.title to calculateConsistency(dates, habit.days)
                    }

                val consistencies = habitConsistencies.map { it.second }
                val overallConsistency =
                    if (consistencies.isNotEmpty()) consistencies.average().toFloat() else 0f

                val topHabits =
                    habitConsistencies
                        .filter { it.second > 0f }
                        .sortedByDescending { it.second }
                        .take(3)
                        .map { HabitRanking(it.first, it.second) }

                OverallAnalytics(
                    heatMapData = prepareHeatMapData(scopedStatuses),
                    weekDayFrequencyData =
                        prepareWeekDayFrequencyData(scopedStatuses.map { it.date }),
                    consistency = overallConsistency,
                    topHabits = topHabits,
                )
            }
            .flowOn(Dispatchers.Default)
    }

    override fun getHabitCategoriesFlow(): Flow<List<HabitCategory>> = habitCategories

    override suspend fun getHabitCategories(): List<HabitCategory> {
        return categoryDao.getCategories().map { it.toHabitCategory() }
    }

    override suspend fun upsertHabitCategory(category: HabitCategory) {
        categoryDao.upsertCategory(category.toHabitCategoryEntity())
    }

    override suspend fun deleteHabitCategory(category: HabitCategory) {
        habitDao.deleteHabitsByCategory(category.id)
        categoryDao.deleteCategory(category.toHabitCategoryEntity())
    }

    override fun getHabitsWithTodayStatus(): Flow<List<Pair<Habit, HabitStatus?>>> {
        return habits
            .combine(habitStatuses) { habitsFlow, statusFlow ->
                habitsFlow.map { habit ->
                    val statusForToday =
                        statusFlow.firstOrNull {
                            it.habitId == habit.id && it.date == LocalDate.now()
                        }

                    habit to statusForToday
                }
            }
            .flowOn(Dispatchers.Default)
    }

    override suspend fun getStatusForHabit(id: Long): List<HabitStatus> {
        return habitStatusDao.getStatusForHabit(id).map { it.toHabitStatus() }
    }

    override suspend fun insertHabitStatus(habitStatus: HabitStatus) {
        // A habit has at most one status per day, replace any previous value instead of duplicating
        // it
        habitStatusDao.deleteStatus(habitStatus.habitId, habitStatus.date)
        habitStatusDao.insertHabitStatus(habitStatus.toHabitStatusEntity())

        if (habitStatus.date == LocalDate.now()) {
            notificationManager.cancelNotification(habitId = habitStatus.habitId.toInt())
        }
    }

    override suspend fun deleteHabitStatus(habitId: Long, date: LocalDate) {
        habitStatusDao.deleteStatus(habitId, date)
    }

    override suspend fun getCompletedHabitsForDate(date: LocalDate): Map<Habit, Double?> {
        val completedStatuses = habitStatusDao.getCompletedStatuses(date).map { it.toHabitStatus() }
        val habitsList = habitDao.getAllHabits().map { it.toHabit() }
        return habitsList
            .mapNotNull { habit ->
                val status = completedStatuses.firstOrNull { it.habitId == habit.id }
                if (status != null) habit to status.value else null
            }
            .associate { it.first to it.second }
    }
}
