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

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.compose.heatmapcalendar.rememberHeatMapCalendarState
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.minusMonths
import com.kizitonwose.calendar.core.now
import com.shub39.grit.core.habits.WeeklyTimePeriod
import com.shub39.grit.core.habits.isMeasurable
import com.shub39.grit.shared.ui.LocalWindowSizeClass
import com.shub39.grit.shared.ui.WindowSize.Companion.getGridMinWidth
import com.shub39.grit.shared.ui.WindowSize.Companion.isWidthExpanded
import com.shub39.grit.shared.ui.components.ExpressiveTopBar
import com.shub39.grit.shared.ui.components.GritDialog
import com.shub39.grit.shared.ui.components.LazierGrid
import com.shub39.grit.shared.ui.habit.HabitState
import com.shub39.grit.shared.ui.habit.HabitsAction
import com.shub39.grit.shared.ui.habit.ui.component.HabitStatusDialog
import com.shub39.grit.shared.ui.habit.ui.component.HabitUpsertSheet
import com.shub39.grit.shared.ui.habit.ui.component.stats.CalendarMap
import com.shub39.grit.shared.ui.habit.ui.component.stats.StartStats
import com.shub39.grit.shared.ui.habit.ui.component.stats.Targets
import com.shub39.grit.shared.ui.habit.ui.component.stats.WeekDayBreakdown
import com.shub39.grit.shared.ui.habit.ui.component.stats.WeeklyActivity
import com.shub39.grit.shared.ui.habit.ui.component.stats.WeeklyHeatMap
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import com.shub39.grit.shared.ui.theme.flexFontRounded
import grit.shared.ui.generated.resources.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private data class InsertMeasuredHabitsStatus(val date: LocalDate, val value: Double)

@Composable
fun AnalyticsPage(
    state: HabitState,
    onAction: (HabitsAction) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    isUserSubscribed: Boolean,
    modifier: Modifier = Modifier,
    // Screenshot seam: lets a caller open the page scrolled to a card it wants to show.
    gridState: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
    // Screenshot seam: the period the weekly chart starts on.
    weeklyTimePeriod: WeeklyTimePeriod = WeeklyTimePeriod.MONTHS_2,
) {
    val windowSizeClass = LocalWindowSizeClass.current

    val currentMonth = remember { YearMonth.now() }
    val currentHabit =
        state.habitsWithAnalytics.find { it.habit.id == state.analyticsHabitId } ?: return

    val heatMapState =
        rememberHeatMapCalendarState(
            startMonth = currentMonth.minusMonths(12),
            endMonth = currentMonth,
            firstVisibleMonth = currentMonth,
            firstDayOfWeek = state.startingDay,
        )
    val calendarState =
        rememberCalendarState(
            startMonth = currentMonth.minusMonths(12),
            endMonth = currentMonth,
            firstVisibleMonth = currentMonth,
            firstDayOfWeek = state.startingDay,
        )

    var insertStatusDialog: InsertMeasuredHabitsStatus? by remember { mutableStateOf(null) }
    var editDialog by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            ExpressiveTopBar(
                titleAlignment = Alignment.Start,
                title = {
                    Text(
                        text = currentHabit.habit.title,
                        modifier = Modifier.basicMarquee(),
                        fontFamily = flexFontEmphasis(),
                    )
                },
                subtitle = {
                    if (currentHabit.habit.description.isNotEmpty()) {
                        Text(
                            text = currentHabit.habit.description,
                            modifier = Modifier.basicMarquee(),
                            fontFamily = flexFontRounded(),
                        )
                    }
                },
                windowInsets =
                    if (windowSizeClass.isWidthExpanded()) {
                        WindowInsets(0)
                    } else {
                        TopAppBarDefaults.windowInsets
                    },
                navigationIcon = {
                    FilledTonalIconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.nav_arrow_back),
                            contentDescription = "Navigate Back",
                        )
                    }
                },
                actions = {
                    OutlinedIconButton(
                        onClick = { deleteDialog = true },
                        shapes =
                            IconButtonShapes(
                                shape = CircleShape,
                                pressedShape = MaterialTheme.shapes.small,
                            ),
                    ) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.delete),
                            contentDescription = "Delete Habit",
                        )
                    }

                    FilledIconButton(
                        onClick = { editDialog = true },
                        shapes =
                            IconButtonShapes(
                                shape = CircleShape,
                                pressedShape = MaterialTheme.shapes.small,
                            ),
                    ) {
                        Icon(
                            imageVector = vectorResource(Res.drawable.edit),
                            contentDescription = "Edit Habit",
                        )
                    }
                },
            )
        },
    ) { padding ->
        val maxWidth = windowSizeClass.getGridMinWidth()
        LazierGrid(
            modifier = Modifier.fillMaxSize(),
            state = gridState,
            columns = StaggeredGridCells.Adaptive(minSize = maxWidth),
            contentPadding = padding,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalItemSpacing = 16.dp,
        ) {
            item {
                StartStats(
                    consistency = currentHabit.consistency,
                    startDate = currentHabit.habit.time.date,
                    bestStreak = currentHabit.bestStreak,
                    currentStreak = currentHabit.currentStreak,
                )
            }

            item {
                WeeklyHeatMap(
                    isMeasurable = currentHabit.habit.isMeasurable(),
                    targetValue = currentHabit.habit.targetValue,
                    heatMapState = heatMapState,
                    statuses = currentHabit.statuses,
                    days = currentHabit.habit.days,
                    onDateClick = { date, value ->
                        if (currentHabit.habit.isMeasurable()) {
                            insertStatusDialog =
                                InsertMeasuredHabitsStatus(date = date, value = value)
                        } else {
                            onAction(HabitsAction.InsertStatus(currentHabit.habit, date))
                        }
                    },
                )
            }

            item {
                CalendarMap(
                    canSeeContent = isUserSubscribed,
                    isMeasurable = currentHabit.habit.isMeasurable(),
                    targetValue = currentHabit.habit.targetValue,
                    calendarState = calendarState,
                    onNavigateToPaywall = onNavigateToPaywall,
                    statuses = currentHabit.statuses,
                    days = currentHabit.habit.days,
                    onNavigateToCalendar = onNavigateToCalendar,
                    onDateClick = { date, value ->
                        if (currentHabit.habit.isMeasurable()) {
                            insertStatusDialog = InsertMeasuredHabitsStatus(date, value)
                        } else {
                            onAction(HabitsAction.InsertStatus(currentHabit.habit, date))
                        }
                    },
                )
            }

            if (currentHabit.habit.isMeasurable()) {
                item {
                    Targets(
                        days = currentHabit.habit.days,
                        measurableTargets = currentHabit.measurableTargets,
                        canSeeContent = isUserSubscribed,
                    )
                }
            }

            item {
                WeeklyActivity(
                    lineChartData = currentHabit.weeklyComparisonData,
                    initialTimePeriod = weeklyTimePeriod,
                    modifier = Modifier.widthIn(max = maxWidth),
                )
            }

            item {
                WeekDayBreakdown(
                    canSeeContent = isUserSubscribed,
                    weekDayData = currentHabit.weekDayFrequencyData,
                    onNavigateToPaywall = onNavigateToPaywall,
                    modifier = Modifier.widthIn(max = maxWidth),
                )
            }
        }
    }

    // delete dialog
    if (deleteDialog) {
        GritDialog(onDismissRequest = { deleteDialog = false }) {
            Column {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier.size(48.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialShapes.Pill.toShape(),
                            ),
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.warning),
                        contentDescription = "Warning",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.delete),
                    style =
                        MaterialTheme.typography.headlineSmall.copy(fontFamily = flexFontEmphasis()),
                )
                Text(
                    text = stringResource(Res.string.delete_warning),
                    style = MaterialTheme.typography.bodyLarge,
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(
                        onClick = { deleteDialog = false },
                        shapes =
                            ButtonShapes(
                                shape = MaterialTheme.shapes.extraLarge,
                                pressedShape = MaterialTheme.shapes.small,
                            ),
                    ) {
                        Text(stringResource(Res.string.cancel))
                    }

                    TextButton(
                        onClick = {
                            onAction(HabitsAction.DeleteHabit(currentHabit.habit))
                            onAction(HabitsAction.PrepareAnalytics(null))
                            deleteDialog = false
                            onNavigateBack()
                        },
                        shapes =
                            ButtonShapes(
                                shape = MaterialTheme.shapes.extraLarge,
                                pressedShape = MaterialTheme.shapes.small,
                            ),
                    ) {
                        Text(stringResource(Res.string.delete))
                    }
                }
            }
        }
    }

    if (editDialog) {
        HabitUpsertSheet(
            habit = currentHabit.habit,
            categories = state.habitCategories,
            onDismissRequest = { editDialog = false },
            onUpsertHabit = { onAction(HabitsAction.UpdateHabit(it)) },
            is24Hr = state.is24Hr,
            isEditSheet = true,
        )
    }

    // insert measured habit status dialog
    insertStatusDialog?.let { dialog ->
        HabitStatusDialog(
            modifier = Modifier,
            onDismissRequest = { insertStatusDialog = null },
            habit = currentHabit.habit,
            value = dialog.value,
            onAddStatus = { value ->
                onAction(
                    HabitsAction.InsertMeasuredStatus(
                        habit = currentHabit.habit,
                        date = dialog.date,
                        value = value,
                    )
                )
            },
        )
    }
}
