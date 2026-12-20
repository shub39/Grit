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
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.shub39.grit.shared.ui.LocalProgressiveBlurEnabled
import com.shub39.grit.shared.ui.LocalWindowSizeClass
import com.shub39.grit.shared.ui.WindowSize.Companion.isWidthCompact
import com.shub39.grit.shared.ui.progressiveBlurPossible

/**
 * Adds [extra] to [content] without reading either of them up front.
 *
 * The sum is computed lazily on read because `Scaffold` hands its body a single [PaddingValues]
 * instance whose values change in place as the top bar is measured. Reading it eagerly in
 * composition leaves only two options, both wrong: cache the result and freeze the padding at
 * whichever height the chrome happened to measure first (on the first frame of a process the window
 * insets have not been dispatched yet, so that height is short by the status bar), or re-read it on
 * every composition and recompose the whole page on every frame of the app bar collapse. Read from
 * the layout phase instead and the current value arrives without either cost.
 */
@Stable
internal class CombinedPaddingValues(
    private val content: PaddingValues,
    private val extra: PaddingValues,
) : PaddingValues {
    override fun calculateTopPadding(): Dp =
        content.calculateTopPadding() + extra.calculateTopPadding()

    override fun calculateBottomPadding(): Dp =
        content.calculateBottomPadding() + extra.calculateBottomPadding()

    override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
        content.calculateLeftPadding(layoutDirection) + extra.calculateLeftPadding(layoutDirection)

    override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
        content.calculateRightPadding(layoutDirection) +
            extra.calculateRightPadding(layoutDirection)
}

/** Space reserved by the app chrome that is drawn on top of the page content. */
object PageInsets {
    /** Height of the navigation bar container that overlays the page on compact windows. */
    val NavBarHeight: Dp = 80.dp

    /** Standard gap between page content and the window edges. */
    val Edge: Dp = 16.dp
}

/** Which edges of a lazily laid out page fade out behind the app chrome. */
enum class LazierBlur {
    /** No blur at all. */
    None,

    /** Fade out at the top edge, behind the top bar. */
    Top,
}

/** Defaults shared by [LazierColumn] and [LazierGrid]. */
object LazierDefaults {
    private val EdgeBlur: Dp = 24.dp

    /**
     * Bottom space taken by the navigation bar that overlays the page, or zero when the navigation
     * rail is used instead.
     */
    @Composable
    fun navBarClearance(): Dp =
        if (LocalWindowSizeClass.current.isWidthCompact()) PageInsets.NavBarHeight else 0.dp

    @Composable
    fun appBarClearance(): Dp = if (LocalWindowSizeClass.current.isWidthCompact()) 6.dp else 0.dp

    /** Edge and top padding, plus clearance for the overlaid navigation bar on compact windows. */
    @Composable
    fun pagePadding(): PaddingValues =
        PaddingValues(
            start = PageInsets.Edge,
            end = PageInsets.Edge,
            top = PageInsets.Edge + appBarClearance(),
            bottom = PageInsets.Edge + navBarClearance(),
        )

    /**
     * Adds [pagePadding] on top of the padding handed over by `Scaffold`. Use this for scroll
     * containers that are not a [LazierColumn] or [LazierGrid], for example the calendars.
     */
    @Composable
    fun contentPaddingWith(scaffoldPadding: PaddingValues): PaddingValues {
        val direction = LocalLayoutDirection.current
        val page = pagePadding()

        return PaddingValues(
            start =
                scaffoldPadding.calculateStartPadding(direction) +
                    page.calculateStartPadding(direction),
            end =
                scaffoldPadding.calculateEndPadding(direction) +
                    page.calculateEndPadding(direction),
            top = scaffoldPadding.calculateTopPadding() + page.calculateTopPadding(),
            bottom = scaffoldPadding.calculateBottomPadding() + page.calculateBottomPadding(),
        )
    }

    /**
     * Applies the progressive edge blur requested by [blur], if the platform supports it and the
     * user has not turned it off in the Look and Feel settings.
     */
    @Composable
    fun Modifier.lazierEdgeBlur(blur: LazierBlur): Modifier {
        val spec = edgeBlurSpec(blur) ?: return this

        return this.blur(blurRadiusSpec = spec)
    }

    /**
     * Progressive blur that fades the scrolling content out at the requested edges. Returns null
     * when no blur is requested, when the platform cannot render progressive blur, or when the user
     * disabled it through [LocalProgressiveBlurEnabled].
     */
    @Composable
    fun edgeBlurSpec(edges: LazierBlur): BlurRadiusSpec? {
        if (edges == LazierBlur.None || !progressiveBlurPossible()) return null
        if (!LocalProgressiveBlurEnabled.current) return null

        val blurTop = edges == LazierBlur.Top || edges == LazierBlur.Top

        return when {
            blurTop ->
                BlurRadiusSpec.verticalGradient(
                    listOf(BlurStop(0f, EdgeBlur), BlurStop(0.13f, 0.dp), BlurStop(1f, 0.dp))
                )

            else -> null
        }
    }
}
