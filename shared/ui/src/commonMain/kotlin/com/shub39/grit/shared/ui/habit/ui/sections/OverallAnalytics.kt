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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kizitonwose.calendar.compose.heatmapcalendar.rememberHeatMapCalendarState
import com.kizitonwose.calendar.core.minusMonths
import com.kizitonwose.calendar.core.now
import com.shub39.grit.shared.ui.LocalWindowSizeClass
import com.shub39.grit.shared.ui.WindowSize.Companion.getGridMinWidth
import com.shub39.grit.shared.ui.WindowSize.Companion.isWidthExpanded
import com.shub39.grit.shared.ui.components.ExpressiveTopBar
import com.shub39.grit.shared.ui.components.LazierGrid
import com.shub39.grit.shared.ui.habit.HabitState
import com.shub39.grit.shared.ui.habit.HabitsAction
import com.shub39.grit.shared.ui.habit.filterByCategory
import com.shub39.grit.shared.ui.habit.ui.component.stats.HabitHeatMap
import com.shub39.grit.shared.ui.habit.ui.component.stats.WeekDayBreakdown
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import com.shub39.grit.shared.ui.theme.flexFontRounded
import grit.shared.ui.generated.resources.*
import kotlin.math.roundToInt
import kotlinx.datetime.YearMonth
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun OverallAnalytics(
    state: HabitState,
    onAction: (HabitsAction) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    onNavigateToCalendarHeatMap: () -> Unit,
    showNavigateBack: Boolean = true,
    isUserSubscribed: Boolean,
    modifier: Modifier = Modifier,
    // Screenshot seam: lets a caller open the page scrolled to a card it wants to show.
    gridState: LazyStaggeredGridState = rememberLazyStaggeredGridState(),
) {
    val windowSizeClass = LocalWindowSizeClass.current

    val currentMonth = remember { YearMonth.now() }
    val heatMapState =
        rememberHeatMapCalendarState(
            startMonth = currentMonth.minusMonths(12),
            endMonth = currentMonth,
            firstVisibleMonth = currentMonth,
            firstDayOfWeek = state.startingDay,
        )

    Scaffold(
        modifier = modifier,
        topBar = {
            ExpressiveTopBar(
                title = {
                    Text(
                        text = stringResource(Res.string.overall_analytics),
                        fontFamily = flexFontEmphasis(),
                    )
                },
                windowInsets =
                    if (windowSizeClass.isWidthExpanded()) {
                        WindowInsets(0)
                    } else {
                        TopAppBarDefaults.windowInsets
                    },
                navigationIcon = {
                    if (showNavigateBack) {
                        FilledTonalIconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.nav_arrow_back),
                                contentDescription = "Navigate Back",
                            )
                        }
                    }
                },
                bottomContent = {
                    if (state.habitCategories.isNotEmpty()) {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 16.dp),
                        ) {
                            item {
                                ToggleButton(
                                    checked = state.analyticsCategoryId == null,
                                    onCheckedChange = {
                                        onAction(HabitsAction.ChangeAnalyticsCategory(null))
                                    },
                                ) {
                                    Text(text = stringResource(Res.string.all))
                                }
                            }

                            items(
                                items = state.habitCategories,
                                key = { it.id },
                                contentType = { "category" },
                            ) { category ->
                                ToggleButton(
                                    checked = state.analyticsCategoryId == category.id,
                                    onCheckedChange = {
                                        onAction(HabitsAction.ChangeAnalyticsCategory(category.id))
                                    },
                                ) {
                                    Text(text = category.name)
                                }
                            }
                        }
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
                Row(
                    modifier = Modifier.fillMaxWidth().widthIn(max = maxWidth),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { state.overallAnalytics.consistency },
                            strokeCap = StrokeCap.Round,
                            strokeWidth = 36.dp,
                            modifier = Modifier.size(200.dp),
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text =
                                    "${(state.overallAnalytics.consistency * 100).roundToInt()}%",
                                style =
                                    MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = flexFontRounded(),
                                        color = MaterialTheme.colorScheme.primary,
                                    ),
                            )
                            Text(
                                text = stringResource(Res.string.consistency),
                                style =
                                    MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = flexFontRounded(),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    ),
                            )
                        }
                    }

                    if (state.overallAnalytics.topHabits.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            state.overallAnalytics.topHabits.forEachIndexed { index, habit ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style =
                                            MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = flexFontRounded(),
                                                color = MaterialTheme.colorScheme.primary,
                                            ),
                                    )
                                    Column {
                                        Text(
                                            text = habit.title,
                                            style =
                                                MaterialTheme.typography.titleSmall.copy(
                                                    fontFamily = flexFontRounded(),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${(habit.consistency * 100).roundToInt()}%",
                                            style =
                                                MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = flexFontRounded(),
                                                    color =
                                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                HabitHeatMap(
                    heatMapState = heatMapState,
                    heatMapData = state.overallAnalytics.heatMapData,
                    modifier = Modifier.widthIn(max = maxWidth),
                    totalHabits =
                        state.habitsWithAnalytics.filterByCategory(state.analyticsCategoryId).size,
                    onNavigateToCalendarHeatMap = onNavigateToCalendarHeatMap,
                )
            }

            item {
                WeekDayBreakdown(
                    canSeeContent = isUserSubscribed,
                    weekDayData = state.overallAnalytics.weekDayFrequencyData,
                    onNavigateToPaywall = onNavigateToPaywall,
                    modifier = Modifier.widthIn(max = maxWidth),
                )
            }
        }
    }
}
