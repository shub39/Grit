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

import androidx.compose.ui.graphics.Color
import com.shub39.grit.core.habits.CalendarType
import com.shub39.grit.core.habits.WeeklyTimePeriod
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * The app screen drawn inside a marketing frame.
 *
 * The `SPLIT` values mirror the app's own multi pane scenes: [HABITS_ANALYTICS_SPLIT] and
 * [HABITS_OVERALL_SPLIT] are the 40/60 `ListDetailScene` of the habits list plus a detail page, and
 * [ANALYTICS_CALENDAR_SPLIT] is the 50/50 `TwoPaneScene` of a habit's analytics plus its calendar.
 */
@Serializable
enum class ScreenKind {
    TASKS,
    HABITS,
    HABIT_ANALYTICS,
    OVERALL_ANALYTICS,
    HABITS_ANALYTICS_SPLIT,
    HABITS_OVERALL_SPLIT,
    ANALYTICS_CALENDAR_SPLIT,
}

/** Aspect ratio of the frame. Phone frames are 1620x2880, wide frames 3840x2160. */
@Serializable
enum class FrameLayout {
    PHONE,
    WIDE,
}

/**
 * One marketing screenshot, as described by `frames.json`.
 *
 * Everything a copywriter or designer may want to change lives here and not in Kotlin: the file
 * name, the headline, which screen is shown, which fixtures it uses, how far it is scrolled and the
 * palette of the frame.
 *
 * @param file the PNG file name inside the output directory, e.g. `1.png`.
 * @param headline the bold copy in the top left corner.
 * @param screen which app screen is rendered inside the panel.
 * @param layout phone (portrait) or wide (landscape) frame.
 * @param habit key of the demo habit in `sample_habits.json`, for the analytics screens.
 * @param habitCategory category name the overall analytics page is filtered by, null for all.
 * @param gridScrollItem first visible item of the analytics grid, see `AnalyticsPage`.
 * @param gridScrollOffset pixel offset of [gridScrollItem], see `AnalyticsPage`.
 * @param weeklyPeriod `WeeklyTimePeriod` name shown on the weekly chart, e.g. `MONTHS_4`.
 * @param calendarType `CalendarType` name, `MONTH` or `YEAR`.
 * @param background frame background, `#rrggbb`.
 * @param seedColor Material seed colour of the app inside the panel, `#rrggbb`.
 * @param headlineColor colour of the headline, `#rrggbb`.
 */
@Serializable
data class FrameConfig(
    val file: String,
    val headline: String,
    val screen: ScreenKind,
    val layout: FrameLayout,
    val habit: String? = null,
    val habitCategory: String? = null,
    val gridScrollItem: Int = 0,
    val gridScrollOffset: Int = 0,
    val weeklyPeriod: String? = null,
    val calendarType: String? = null,
    val background: String,
    val seedColor: String,
    val headlineColor: String,
)

/** Parses `#rgb`, `#rrggbb` and `#aarrggbb` colours. */
fun String.toColour(): Color {
    val hex = removePrefix("#")
    val argb =
        when (hex.length) {
            6 -> 0xFF000000L or hex.toLong(16)
            8 -> hex.toLong(16)
            else -> error("Unsupported colour '$this', expected #rrggbb or #aarrggbb")
        }
    return Color(argb.toInt())
}

/** `MONTHS_4` -> [WeeklyTimePeriod.MONTHS_4], null stays null. */
fun String?.toWeeklyPeriod(): WeeklyTimePeriod? =
    WeeklyTimePeriod.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }

/** `YEAR` -> [CalendarType.YEAR], null stays null. */
fun String?.toCalendarType(): CalendarType? =
    CalendarType.entries.firstOrNull { it.name.equals(this, ignoreCase = true) }

private val framesJson = Json { ignoreUnknownKeys = true }

/** Parses the frame list, keeping the order of the JSON array. */
fun parseFrames(json: String): List<FrameConfig> = framesJson.decodeFromString(json)

/** `1.png` -> `1`, used by the `--only` flag. */
fun FrameConfig.number(): Int = file.removeSuffix(".png").toIntOrNull() ?: -1
