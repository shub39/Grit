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
package com.shub39.grit.shared.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.shub39.grit.shared.ui.LocalWindowSizeClass
import com.shub39.grit.shared.ui.isWidthCompact

private val NavBarHeight: Dp = 80.dp
private val PageEdge: Dp = 16.dp
private val AppBarClearance: Dp = 6.dp

@Composable
fun pageNavBarClearance(): Dp =
    if (LocalWindowSizeClass.current.isWidthCompact()) NavBarHeight else 0.dp

@Stable
private class CombinedPaddingValues(
    private val scaffold: PaddingValues,
    private val page: PaddingValues,
) : PaddingValues {
    override fun calculateTopPadding(): Dp =
        scaffold.calculateTopPadding() + page.calculateTopPadding()

    override fun calculateBottomPadding(): Dp =
        scaffold.calculateBottomPadding() + page.calculateBottomPadding()

    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        scaffold.calculateLeftPadding(layoutDirection) + page.calculateLeftPadding(layoutDirection)

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        scaffold.calculateRightPadding(layoutDirection) +
            page.calculateRightPadding(layoutDirection)
}

@Composable
fun pageContentPadding(scaffoldPadding: PaddingValues): PaddingValues {
    val windowSizeClass = LocalWindowSizeClass.current
    val pagePadding =
        remember(windowSizeClass) {
            val compact = windowSizeClass.isWidthCompact()

            PaddingValues(
                start = PageEdge,
                end = PageEdge,
                top = PageEdge + if (compact) AppBarClearance else 0.dp,
                bottom = PageEdge + if (compact) NavBarHeight else 0.dp,
            )
        }

    return remember(scaffoldPadding, pagePadding) {
        CombinedPaddingValues(scaffoldPadding, pagePadding)
    }
}
