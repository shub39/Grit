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
package com.shub39.grit.core.habits

import kotlinx.datetime.LocalDate

typealias WeeklyComparisonData = List<Double>

typealias WeekDayFrequencyData = Map<String, Int>

data class Target(val progress: Double, val target: Double)

data class MeasurableTargets(
    val dailyTarget: Target,
    val weeklyTarget: Target,
    val monthlyTarget: Target,
    val quarterlyTarget: Target,
    val yearlyTarget: Target,
)

/** Grouped model for [habit] and its constituent analytics calculated from [statuses] */
data class HabitWithAnalytics(
    val habit: Habit,
    val consistency: Float,
    val statuses: List<HabitStatus>,
    val weeklyComparisonData: WeeklyComparisonData,
    val weekDayFrequencyData: WeekDayFrequencyData,
    val measurableTargets: MeasurableTargets,
    val currentStreak: Int,
    val bestStreak: Int,
    val startedDaysAgo: Long,
) {
    /**
     * [statuses] indexed by date, built once per instance.
     *
     * Every calendar and heat map cell looks up the status of its own day plus both neighbours, so
     * scanning [statuses] for each lookup is O(n) per cell and O(n^2) per calendar pass. Reading
     * from this map makes each of those lookups O(1).
     */
    val statusByDate: Map<LocalDate, HabitStatus> = statuses.associateBy { it.date }
}
