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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.shub39.grit.shared.ui.theme.flexFontRounded

/**
 * Every measurement of a marketing frame, in device pixels.
 *
 * The values were taken from the screenshots that are already on the store listing, so a re-render
 * lands on the same gutters and the same headline position.
 *
 * @param widthPx frame width in pixels.
 * @param heightPx frame height in pixels.
 * @param density screen density the frame is rendered at.
 * @param sideMarginPx left and right gutter of the rounded panel.
 * @param headlineTopPx top padding of the headline, measured from the top of the frame.
 * @param panelTopPx y coordinate where the rounded panel starts.
 * @param cornerRadiusPx radius of the panel's top corners.
 * @param headlineSizePx font size of the headline.
 * @param appDensity density the app inside the panel is laid out at. Higher than [density] so the
 *   screens read like a device screenshot scaled up into the panel, which is how the current store
 *   images were made: the app gets a phone sized window instead of the full panel width.
 */
data class FrameMetrics(
    val widthPx: Int,
    val heightPx: Int,
    val density: Float,
    val sideMarginPx: Int,
    val headlineTopPx: Int,
    val panelTopPx: Int,
    val cornerRadiusPx: Int,
    val headlineSizePx: Float,
    val appDensity: Float,
) {
    /** Width of the panel in app dp, the window the app is laid out in. */
    val contentWidthDp: Int
        get() = ((widthPx - 2 * sideMarginPx) / appDensity).toInt()

    /** Height of the panel in app dp. */
    val contentHeightDp: Int
        get() = ((heightPx - panelTopPx) / appDensity).toInt()

    companion object {
        val PHONE =
            FrameMetrics(
                widthPx = 1620,
                heightPx = 2880,
                density = 3f,
                sideMarginPx = 64,
                headlineTopPx = 136,
                panelTopPx = 368,
                cornerRadiusPx = 58,
                headlineSizePx = 118f,
                appDensity = 3.5f,
            )

        val WIDE =
            FrameMetrics(
                widthPx = 3840,
                heightPx = 2160,
                density = 3f,
                sideMarginPx = 120,
                headlineTopPx = 87,
                panelTopPx = 300,
                cornerRadiusPx = 58,
                headlineSizePx = 118f,
                appDensity = 4f,
            )

        fun of(layout: FrameLayout): FrameMetrics =
            when (layout) {
                FrameLayout.PHONE -> PHONE
                FrameLayout.WIDE -> WIDE
            }
    }
}

/**
 * The reusable chrome of a store screenshot: a tinted background, a bold headline in the top left
 * and a rounded panel that holds a real app screen and runs off the bottom of the frame.
 *
 * Every metric comes from [metrics], so the whole set can be restyled in one place.
 */
@Composable
fun MarketingFrame(
    metrics: FrameMetrics,
    background: Color,
    headlineColor: Color,
    headline: String,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val sideMargin = density.pxToDp(metrics.sideMarginPx)
    val headlineTop = density.pxToDp(metrics.headlineTopPx)
    val panelTop = density.pxToDp(metrics.panelTopPx)
    val corner = density.pxToDp(metrics.cornerRadiusPx)
    val headlineSize = density.pxToSp(metrics.headlineSizePx)

    Box(modifier = Modifier.fillMaxSize().background(background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // A fixed height box keeps the panel at the same y whatever the headline metrics are.
            Box(modifier = Modifier.fillMaxWidth().height(panelTop)) {
                Text(
                    text = headline,
                    color = headlineColor,
                    fontSize = headlineSize,
                    fontFamily = flexFontRounded(),
                    letterSpacing = 0.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(start = sideMargin, top = headlineTop),
                )
            }

            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = sideMargin)
                        .clip(RoundedCornerShape(topStart = corner, topEnd = corner))
            ) {
                content()
            }
        }
    }
}

/** Converts a pixel measurement of the design into dp at the current density. */
private fun Density.pxToDp(px: Int) = Dp(px / density)

/** Converts a pixel measurement of the design into sp at the current density. */
private fun Density.pxToSp(px: Float) = (px / density).sp
