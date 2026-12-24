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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

enum class ExpressiveTopBarStyle {
    CENTER_ALIGNED,
    LARGE_FLEXIBLE,
}

@Composable
fun ExpressiveTopBar(
    title: @Composable (() -> Unit),
    modifier: Modifier = Modifier,
    subtitle: (@Composable () -> Unit)? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: (@Composable () -> Unit)? = null,
    titleAlignment: Alignment.Horizontal? = null,
    style: ExpressiveTopBarStyle = ExpressiveTopBarStyle.CENTER_ALIGNED,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    expandedHeight: Dp = Dp.Unspecified,
    maxWidth: Dp? = null,
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
    contentPadding: PaddingValues = TopAppBarDefaults.ContentPadding,
) {
    val alignment = titleAlignment ?: Alignment.Start

    val useLargeBar = style == ExpressiveTopBarStyle.LARGE_FLEXIBLE
    val barModifier =
        if (maxWidth == null) {
            modifier.background(brush = expressiveTopBarGradient())
        } else {
            modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .widthIn(max = maxWidth)
                .background(brush = expressiveTopBarGradient())
        }

    Column(modifier = barModifier) {
        val colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
            )

        when {
            useLargeBar ->
                LargeFlexibleTopAppBar(
                    title = title,
                    subtitle = subtitle,
                    titleHorizontalAlignment = alignment,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    expandedHeight = expandedHeight,
                    windowInsets = windowInsets,
                    colors = colors,
                    scrollBehavior = scrollBehavior,
                )

            subtitle == null && alignment == Alignment.CenterHorizontally ->
                CenterAlignedTopAppBar(
                    title = title,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    windowInsets = windowInsets,
                    colors = colors,
                    contentPadding = contentPadding,
                )

            else ->
                TopAppBar(
                    title = title,
                    subtitle = subtitle ?: {},
                    titleHorizontalAlignment = alignment,
                    navigationIcon = navigationIcon,
                    actions = actions,
                    windowInsets = windowInsets,
                    colors = colors,
                    contentPadding = contentPadding,
                )
        }

        bottomContent?.invoke()
    }
}

@Composable
private fun expressiveTopBarGradient(): Brush {
    val surface = colorScheme.surface

    return remember(surface) {
        Brush.verticalGradient(
            0f to surface,
            0.35f to surface.copy(0.98f),
            0.7f to surface.copy(0.9f),
            1f to Color.Transparent,
        )
    }
}
