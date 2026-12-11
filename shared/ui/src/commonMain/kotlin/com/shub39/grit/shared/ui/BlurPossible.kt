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
package com.shub39.grit.shared.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.shub39.grit.core.theme.defaultProgressiveBlurEnabled

/** is Blur possible on this platform? */
expect fun blurPossible(): Boolean

expect fun progressiveBlurPossible(): Boolean

/**
 * Whether the progressive edge blur behind the app chrome is enabled. Provided by
 * [com.shub39.grit.shared.ui.theme.GritTheme] from the user preference, so every page level scroll
 * container picks it up without being told explicitly.
 */
val LocalProgressiveBlurEnabled = staticCompositionLocalOf { defaultProgressiveBlurEnabled() }
