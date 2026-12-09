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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.window.core.layout.WindowSizeClass
import com.shub39.grit.core.habits.CalendarType
import com.shub39.grit.core.habits.WeeklyTimePeriod
import com.shub39.grit.core.theme.AppTheme
import com.shub39.grit.core.theme.Theme
import com.shub39.grit.shared.ui.LocalWindowSizeClass
import com.shub39.grit.shared.ui.habit.ui.sections.AnalyticsPage
import com.shub39.grit.shared.ui.habit.ui.sections.Calendar
import com.shub39.grit.shared.ui.habit.ui.sections.HabitsList
import com.shub39.grit.shared.ui.habit.ui.sections.OverallAnalytics
import com.shub39.grit.shared.ui.navigation.Habits
import com.shub39.grit.shared.ui.navigation.NavRail
import com.shub39.grit.shared.ui.navigation.Routes
import com.shub39.grit.shared.ui.navigation.Tasks
import com.shub39.grit.shared.ui.task.ui.TasksPage
import com.shub39.grit.shared.ui.theme.GritTheme

/**
 * The theme and window size class a frame's screens are rendered with.
 *
 * The seed colour drives every Material surface inside the panel, which is how the current
 * screenshots were made: a dark scheme tinted by the frame's palette.
 */
@Composable
fun FrameComposition(frame: FrameConfig) {
    GritTheme(
        theme = Theme(appTheme = AppTheme.DARK, seedColor = frame.seedColor.toColour().toArgb())
    ) {
        val metrics = FrameMetrics.of(frame.layout)

        MarketingFrame(
            metrics = metrics,
            background = frame.background.toColour(),
            headlineColor = frame.headlineColor.toColour(),
            headline = frame.headline,
        ) {
            CompositionLocalProvider(
                LocalDensity provides Density(metrics.appDensity, fontScale = 1f),
                LocalWindowSizeClass provides frame.layout.sizeClass(metrics),
            ) {
                FrameShell(frame) { FrameScreen(frame) }
            }
        }
    }
}

/**
 * The window size class the app is given: the panel measured in app dp, minus the navigation rail
 * on a wide frame, which is what the app sees once the rail has taken its share of the width.
 */
private fun FrameLayout.sizeClass(metrics: FrameMetrics): WindowSizeClass =
    when (this) {
        FrameLayout.PHONE ->
            WindowSizeClass(
                minWidthDp = metrics.contentWidthDp,
                minHeightDp = metrics.contentHeightDp,
            )
        FrameLayout.WIDE ->
            WindowSizeClass(
                minWidthDp = metrics.contentWidthDp - NAV_RAIL_WIDTH_DP,
                minHeightDp = metrics.contentHeightDp,
            )
    }

private const val NAV_RAIL_WIDTH_DP = 80

/**
 * Mirrors `ResponsiveNavigationSceneDecorator`: a wide window gets the navigation rail next to the
 * scene, a compact one gets the scene alone.
 */
@Composable
private fun FrameShell(frame: FrameConfig, content: @Composable () -> Unit) {
    if (frame.layout != FrameLayout.WIDE) {
        content()
        return
    }

    Row(modifier = Modifier.fillMaxSize()) {
        NavRail(currentRoute = frame.screen.topLevelRoute(), onNavigate = {})
        Box(modifier = Modifier.weight(1f)) { content() }
    }
}

private fun ScreenKind.topLevelRoute(): Routes =
    when (this) {
        ScreenKind.TASKS -> Tasks
        else -> Habits
    }

/** Renders the app screen of [frame] inside the marketing frame panel. */
@Composable
private fun FrameScreen(frame: FrameConfig) {
    when (frame.screen) {
        ScreenKind.TASKS ->
            TasksPage(
                isPlusUser = true,
                onOpenPaywall = {},
                state = SampleData.taskState(),
                onAction = {},
            )

        ScreenKind.HABITS -> HabitsPane(frame)

        ScreenKind.HABIT_ANALYTICS -> AnalyticsPane(frame)

        ScreenKind.OVERALL_ANALYTICS -> OverallPane(frame)

        // ListDetailScene: 40/60 list and detail.
        ScreenKind.HABITS_ANALYTICS_SPLIT ->
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(0.4f).fillMaxHeight()) { HabitsPane(frame) }
                Box(modifier = Modifier.weight(0.6f).fillMaxHeight()) { AnalyticsPane(frame) }
            }

        ScreenKind.HABITS_OVERALL_SPLIT ->
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(0.4f).fillMaxHeight()) { HabitsPane(frame) }
                Box(modifier = Modifier.weight(0.6f).fillMaxHeight()) { OverallPane(frame) }
            }

        // TwoPaneScene: 50/50 analytics and calendar.
        ScreenKind.ANALYTICS_CALENDAR_SPLIT ->
            Row(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(0.5f).fillMaxHeight()) { AnalyticsPane(frame) }
                Box(modifier = Modifier.weight(0.5f).fillMaxHeight()) { CalendarPane(frame) }
            }
    }
}

@Composable
private fun HabitsPane(frame: FrameConfig) {
    HabitsList(
        state = SampleData.habitState(analyticsHabit = frame.habit),
        onAction = {},
        onNavigateToAnalytics = {},
        onNavigateToOverallAnalytics = {},
        isUserSubscribed = true,
        onNavigateToPaywall = {},
    )
}

@Composable
private fun AnalyticsPane(frame: FrameConfig) {
    AnalyticsPage(
        state = SampleData.habitState(analyticsHabit = frame.habit),
        onAction = {},
        onNavigateBack = {},
        onNavigateToPaywall = {},
        onNavigateToCalendar = {},
        isUserSubscribed = true,
        gridState =
            rememberLazyStaggeredGridState(
                initialFirstVisibleItemIndex = frame.gridScrollItem,
                initialFirstVisibleItemScrollOffset = frame.gridScrollOffset,
            ),
        weeklyTimePeriod = frame.weeklyPeriod.toWeeklyPeriod() ?: WeeklyTimePeriod.MONTHS_2,
    )
}

@Composable
private fun OverallPane(frame: FrameConfig) {
    OverallAnalytics(
        state = SampleData.habitState(analyticsCategory = frame.habitCategory),
        onAction = {},
        onNavigateBack = {},
        onNavigateToPaywall = {},
        onNavigateToCalendarHeatMap = {},
        showNavigateBack = false,
        isUserSubscribed = true,
        gridState =
            rememberLazyStaggeredGridState(
                initialFirstVisibleItemIndex = frame.gridScrollItem,
                initialFirstVisibleItemScrollOffset = frame.gridScrollOffset,
            ),
    )
}

@Composable
private fun CalendarPane(frame: FrameConfig) {
    Calendar(
        state = SampleData.habitState(analyticsHabit = frame.habit),
        onDateClick = { _, _, _ -> },
        onNavigateBack = {},
        initialType = frame.calendarType.toCalendarType() ?: CalendarType.MONTH,
    )
}
