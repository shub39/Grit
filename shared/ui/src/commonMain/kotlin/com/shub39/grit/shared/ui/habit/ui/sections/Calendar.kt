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

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.compose.VerticalCalendar
import com.kizitonwose.calendar.compose.VerticalYearCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.compose.yearcalendar.rememberYearCalendarState
import com.kizitonwose.calendar.core.Year
import com.kizitonwose.calendar.core.now
import com.shub39.grit.core.habits.CalendarType
import com.shub39.grit.core.habits.Habit
import com.shub39.grit.core.habits.HabitStatus
import com.shub39.grit.core.habits.HabitWithAnalytics
import com.shub39.grit.shared.ui.ContentMaxWidth
import com.shub39.grit.shared.ui.LocalWindowSizeClass
import com.shub39.grit.shared.ui.WindowSize.Companion.isWidthExpanded
import com.shub39.grit.shared.ui.components.ExpressiveTopBar
import com.shub39.grit.shared.ui.components.LazierBlur
import com.shub39.grit.shared.ui.components.LazierDefaults
import com.shub39.grit.shared.ui.components.LazierDefaults.lazierEdgeBlur
import com.shub39.grit.shared.ui.components.ListSelect
import com.shub39.grit.shared.ui.components.PageFill
import com.shub39.grit.shared.ui.habit.HabitState
import com.shub39.grit.shared.ui.habit.daysStartingFrom
import com.shub39.grit.shared.ui.habit.ui.component.CalendarMonthHeader
import com.shub39.grit.shared.ui.habit.ui.component.HabitStatusDialog
import com.shub39.grit.shared.ui.habit.ui.component.MonthlyCalendarDayContent
import com.shub39.grit.shared.ui.habit.ui.component.YearlyCalendarDayContent
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import com.shub39.grit.shared.ui.theme.flexFontRounded
import com.shub39.grit.shared.ui.toStringRes
import grit.shared.ui.generated.resources.*
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private data class ShowInsertStatus(val date: LocalDate, val value: Double)

@Composable
fun Calendar(
    state: HabitState,
    onDateClick: (Habit, LocalDate, Double?) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    // Screenshot seam: the calendar starts on the month or the year view.
    initialType: CalendarType = CalendarType.MONTH,
) {
    var showInsertStatusDialog by remember { mutableStateOf<ShowInsertStatus?>(null) }
    var calendarType by rememberSaveable { mutableStateOf(initialType) }

    val currentHabit =
        state.habitsWithAnalytics.find { it.habit.id == state.analyticsHabitId } ?: return
    val isMeasurable = currentHabit.habit.isMeasurable
    val windowSizeClass = LocalWindowSizeClass.current
    val today = LocalDate.now()
    val edgeWeeks = listOf(state.startingDay, daysStartingFrom(state.startingDay).last())

    Scaffold(
        modifier = modifier,
        topBar = {
            ExpressiveTopBar(
                title = {
                    Text(
                        text = stringResource(Res.string.calendar),
                        fontFamily = flexFontEmphasis(),
                    )
                },
                navigationIcon = {
                    FilledTonalIconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.nav_arrow_back),
                            contentDescription = "Navigate Back",
                        )
                    }
                },
                maxWidth = ContentMaxWidth,
                windowInsets =
                    if (windowSizeClass.isWidthExpanded()) {
                        WindowInsets(0)
                    } else {
                        TopAppBarDefaults.windowInsets
                    },
                bottomContent = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement =
                            Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                    ) {
                        ListSelect(
                            title = null,
                            options = CalendarType.entries.toList(),
                            onSelectedChange = { calendarType = it },
                            labelProvider = { Text(text = stringResource(it.toStringRes())) },
                            selected = calendarType,
                        )
                    }
                },
            )
        },
    ) { padding ->
        AnimatedContent(targetState = calendarType, modifier = Modifier.fillMaxSize()) { type ->
            when (type) {
                YEAR -> {
                    YearlyCalendar(
                        today = today,
                        state = state,
                        modifier = Modifier,
                        doneDates = currentHabit.statuses,
                        currentHabit = currentHabit,
                        edgeWeeks = edgeWeeks,
                        contentPadding = padding,
                        onDateClick = { date, value ->
                            if (isMeasurable) {
                                showInsertStatusDialog = ShowInsertStatus(date, value)
                            } else {
                                onDateClick(currentHabit.habit, date, null)
                            }
                        },
                    )
                }

                MONTH -> {
                    MonthlyCalendar(
                        state = state,
                        doneDates = currentHabit.statuses,
                        today = today,
                        currentHabit = currentHabit,
                        edgeWeeks = edgeWeeks,
                        contentPadding = padding,
                        onDateClick = { date, value ->
                            if (isMeasurable) {
                                showInsertStatusDialog = ShowInsertStatus(date, value)
                            } else {
                                onDateClick(currentHabit.habit, date, null)
                            }
                        },
                    )
                }
            }
        }
    }

    showInsertStatusDialog?.let { dialog ->
        HabitStatusDialog(
            onDismissRequest = { showInsertStatusDialog = null },
            habit = currentHabit.habit,
            value = dialog.value,
            onAddStatus = { onDateClick(currentHabit.habit, dialog.date, it) },
        )
    }
}

@Composable
private fun YearlyCalendar(
    today: LocalDate,
    state: HabitState,
    modifier: Modifier,
    doneDates: List<HabitStatus>,
    currentHabit: HabitWithAnalytics,
    onDateClick: (LocalDate, Double) -> Unit,
    edgeWeeks: List<DayOfWeek>,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) =
    PageFill(modifier = modifier) {
        val calendarState =
            rememberYearCalendarState(
                startYear = Year(2024),
                endYear = Year(today.yearMonth.year),
                firstVisibleYear = Year(today.yearMonth.year),
                firstDayOfWeek = state.startingDay,
            )

        VerticalYearCalendar(
            modifier =
                Modifier.padding(horizontal = 8.dp)
                    .widthIn(max = ContentMaxWidth)
                    .lazierEdgeBlur(LazierBlur.Top),
            contentPadding = LazierDefaults.contentPaddingWith(contentPadding),
            monthHorizontalSpacing = 4.dp,
            monthVerticalSpacing = 4.dp,
            state = calendarState,
            reverseLayout = true,
            calendarScrollPaged = false,
            yearHeader = { calendarYear ->
                Box(
                    modifier =
                        Modifier.padding(start = 4.dp, end = 4.dp, top = 48.dp, bottom = 0.dp)
                ) {
                    Text(
                        text = calendarYear.year.value.toString(),
                        style =
                            MaterialTheme.typography.titleLarge.copy(
                                color = MaterialTheme.colorScheme.secondary,
                                fontFamily = flexFontRounded(),
                            ),
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            },
            monthHeader = { calendarMonth ->
                if (calendarMonth.yearMonth <= today.yearMonth) {
                    CalendarMonthHeader(
                        calendarMonth = calendarMonth,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            },
            dayContent = { day ->
                if (day.date.yearMonth <= today.yearMonth) {
                    YearlyCalendarDayContent(
                        targetValue = currentHabit.habit.targetValue,
                        isMeasurable = currentHabit.habit.isMeasurable,
                        day = day,
                        doneDates = doneDates,
                        today = today,
                        habitDays = currentHabit.habit.days,
                        edgeWeeks = edgeWeeks,
                        onDateClick = onDateClick,
                    )
                }
            },
        )
    }

@Composable
private fun MonthlyCalendar(
    state: HabitState,
    doneDates: List<HabitStatus>,
    today: LocalDate,
    currentHabit: HabitWithAnalytics,
    edgeWeeks: List<DayOfWeek>,
    onDateClick: (LocalDate, Double) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) =
    PageFill(modifier) {
        val calendarState =
            rememberCalendarState(
                startMonth = YearMonth(year = 2024, month = Month.JANUARY),
                endMonth = YearMonth.now(),
                firstVisibleMonth = YearMonth.now(),
                firstDayOfWeek = state.startingDay,
            )

        VerticalCalendar(
            modifier =
                Modifier.padding(horizontal = 16.dp)
                    .widthIn(max = ContentMaxWidth)
                    .lazierEdgeBlur(LazierBlur.Top),
            contentPadding = LazierDefaults.contentPaddingWith(contentPadding),
            state = calendarState,
            reverseLayout = true,
            monthHeader = { calendarMonth -> CalendarMonthHeader(calendarMonth = calendarMonth) },
            dayContent = { day ->
                MonthlyCalendarDayContent(
                    targetValue = currentHabit.habit.targetValue,
                    isMeasurable = currentHabit.habit.isMeasurable,
                    day = day,
                    doneDates = doneDates,
                    today = today,
                    habitDays = currentHabit.habit.days,
                    edgeWeeks = edgeWeeks,
                    onDateClick = onDateClick,
                )
            },
        )
    }
