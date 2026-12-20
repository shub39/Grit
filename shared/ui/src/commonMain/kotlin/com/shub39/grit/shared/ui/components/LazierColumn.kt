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

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListDefaults
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shub39.grit.shared.ui.components.LazierDefaults.lazierEdgeBlur

/**
 * Page level [LazyColumn] that draws the app content edge to edge, scrolling underneath the
 * transparent top bar and the overlaid navigation bar.
 *
 * @param contentPadding padding handed over by `Scaffold`.
 * @param extraPadding insets added on top of [contentPadding]. Defaults to
 *   [LazierDefaults.pagePadding], which reserves the window edges and the navigation bar.
 * @param blur which edges to fade the content out at with a progressive blur. The blur itself can
 *   be turned off for the whole app from the Look and Feel settings.
 */
@Composable
fun LazierColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    extraPadding: PaddingValues = LazierDefaults.pagePadding(),
    blur: LazierBlur = LazierBlur.Top,
    reverseLayout: Boolean = false,
    verticalArrangement: Arrangement.Vertical =
        if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    userScrollEnabled: Boolean = true,
    overscrollEffect: OverscrollEffect? = rememberOverscrollEffect(),
    cacheWindow: LazyLayoutCacheWindow = LazyListDefaults.cacheWindow(state),
    content: LazyListScope.() -> Unit,
) {
    // Keyed on the instances only, never on their values. The padding handed over by `Scaffold`
    // changes in place while the app bar is measured, so summing it here would either freeze the
    // padding at the first measurement - the frame where the window insets have not been dispatched
    // yet, which is why this only ever went wrong on the first composition of the screen - or
    // recompose the page on every frame of the collapse. CombinedPaddingValues reads it in the
    // layout phase, which gets the current value without either cost.
    val resolvedPadding =
        remember(contentPadding, extraPadding) {
            CombinedPaddingValues(contentPadding, extraPadding)
        }

    LazyColumn(
        state = state,
        contentPadding = resolvedPadding,
        reverseLayout = reverseLayout,
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
        flingBehavior = flingBehavior,
        userScrollEnabled = userScrollEnabled,
        overscrollEffect = overscrollEffect,
        cacheWindow = cacheWindow,
        content = content,
        modifier = modifier.lazierEdgeBlur(blur),
    )
}
