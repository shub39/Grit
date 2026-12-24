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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.shub39.grit.core.habits.HabitCategory
import com.shub39.grit.core.habits.HabitWithAnalytics
import com.shub39.grit.core.now
import com.shub39.grit.core.tasks.CategoryColors
import com.shub39.grit.shared.ui.ContentMaxWidth
import com.shub39.grit.shared.ui.components.CompletionConfetti
import com.shub39.grit.shared.ui.components.ExpressiveTopBar
import com.shub39.grit.shared.ui.components.ExpressiveTopBarStyle
import com.shub39.grit.shared.ui.components.PageFill
import com.shub39.grit.shared.ui.habit.HabitState
import com.shub39.grit.shared.ui.habit.HabitsAction
import com.shub39.grit.shared.ui.habit.filterBy
import com.shub39.grit.shared.ui.habit.ui.component.HabitCategoryUpsertSheet
import com.shub39.grit.shared.ui.habit.ui.component.HabitListFABs
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import com.shub39.grit.shared.ui.theme.flexFontRounded
import grit.shared.ui.generated.resources.Res
import grit.shared.ui.generated.resources.collapse
import grit.shared.ui.generated.resources.completed
import grit.shared.ui.generated.resources.expand
import grit.shared.ui.generated.resources.habits
import grit.shared.ui.generated.resources.reorder
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun HabitsList(
    state: HabitState,
    onAction: (HabitsAction) -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToOverallAnalytics: () -> Unit,
    isUserSubscribed: Boolean,
    onNavigateToPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) =
    PageFill(modifier = modifier.fillMaxSize()) {
        var showCategoryAddSheet by rememberSaveable { mutableStateOf(false) }
        var showCategoryEditor by rememberSaveable { mutableStateOf(false) }

        val filteredHabits =
            remember(state.habitsWithAnalytics, state.selectedFilter, state.editState) {
                if (state.editState) state.habitsWithAnalytics
                else state.habitsWithAnalytics.filterBy(state.selectedFilter)
            }

        val lazyListState = rememberLazyListState()
        val scrollBehavior =
            TopAppBarDefaults.enterAlwaysScrollBehavior(
                scrollableState = lazyListState,
                canScroll = { lazyListState.canScrollForward || lazyListState.canScrollBackward },
            )
        LaunchedEffect(scrollBehavior) {
            snapshotFlow { lazyListState.canScrollForward || lazyListState.canScrollBackward }
                .collect { canScrollNow ->
                    if (!canScrollNow) scrollBehavior.state.heightOffset = 0f
                }
        }
        val fabVisible by remember {
            computedStateOf {
                lazyListState.firstVisibleItemIndex == 0 &&
                    lazyListState.firstVisibleItemScrollOffset == 0
            }
        }

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                HabitsTopAppBar(
                    state = state,
                    filteredHabits = filteredHabits,
                    onAction = onAction,
                    scrollBehavior = scrollBehavior,
                    bottomContent = {
                        HabitCategorySelector(
                            state = state,
                            onAction = onAction,
                            enabled = !state.editState,
                            onAddCategoryClick = { showCategoryAddSheet = true },
                            onEditCategoriesClick = { showCategoryEditor = true },
                        )
                    },
                )
            },
            floatingActionButton = {
                HabitListFABs(
                    onNavigateToOverallAnalytics = onNavigateToOverallAnalytics,
                    state = state,
                    fabVisible = fabVisible && !state.editState,
                    onAction = onAction,
                    onNavigateToPaywall = onNavigateToPaywall,
                    isUserSubscribed = isUserSubscribed,
                    modifier = Modifier.padding(start = 32.dp),
                )
            },
        ) { padding ->
            PageFill {
                HabitsListContent(
                    habits = filteredHabits,
                    state = state,
                    onAction = onAction,
                    lazyListState = lazyListState,
                    onNavigateToAnalytics = onNavigateToAnalytics,
                    modifier = Modifier.fillMaxHeight().widthIn(max = ContentMaxWidth),
                    contentPadding = padding,
                )
            }
        }

        if (showCategoryAddSheet) {
            HabitCategoryUpsertSheet(
                category = HabitCategory(name = "", color = CategoryColors.GRAY.color),
                onDismiss = { showCategoryAddSheet = false },
                onUpsertCategory = {
                    onAction(HabitsAction.AddHabitCategory(it))
                    showCategoryAddSheet = false
                },
            )
        }

        if (showCategoryEditor) {
            HabitCategoryEditDialog(
                state = state,
                onAction = onAction,
                onDismissRequest = { showCategoryEditor = false },
            )
        }

        CompletionConfetti(
            completedIds = state.completedHabitIds,
            relevantIds =
                remember(state.habitsWithAnalytics) {
                    val today = LocalDate.now().dayOfWeek
                    state.habitsWithAnalytics
                        .filter { today in it.habit.days }
                        .map { it.habit.id }
                        .toSet()
                },
            isLoaded = state.habitsWithAnalytics.isNotEmpty(),
            modifier = Modifier.fillMaxSize(),
        )
    }

@Composable
private fun HabitsTopAppBar(
    state: HabitState,
    filteredHabits: List<HabitWithAnalytics>,
    onAction: (HabitsAction) -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    bottomContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpressiveTopBar(
        modifier = modifier,
        style = ExpressiveTopBarStyle.LARGE_FLEXIBLE,
        titleAlignment = Alignment.Start,
        scrollBehavior = scrollBehavior,
        maxWidth = ContentMaxWidth,
        bottomContent = bottomContent,
        title = { Text(text = stringResource(Res.string.habits), fontFamily = flexFontEmphasis()) },
        subtitle = {
            Column {
                Text(
                    text =
                        "${filteredHabits.count { state.completedHabitIds.contains(it.habit.id) }}" +
                            "/${filteredHabits.size} " +
                            stringResource(Res.string.completed),
                    fontFamily = flexFontRounded(),
                )
            }
        },
        actions = {
            AnimatedVisibility(
                visible = state.habitsWithAnalytics.isNotEmpty(),
                enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
                exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
            ) {
                Row {
                    FilledTonalIconToggleButton(
                        checked = state.compactHabitView,
                        shapes =
                            IconToggleButtonShapes(
                                shape = CircleShape,
                                checkedShape = MaterialTheme.shapes.small,
                                pressedShape = MaterialTheme.shapes.extraSmall,
                            ),
                        onCheckedChange = { onAction(HabitsAction.OnToggleCompactView(it)) },
                    ) {
                        Icon(
                            painter =
                                painterResource(
                                    if (state.compactHabitView) {
                                        Res.drawable.expand
                                    } else {
                                        Res.drawable.collapse
                                    }
                                ),
                            contentDescription = "Compact View",
                        )
                    }

                    FilledTonalIconToggleButton(
                        checked = state.editState,
                        shapes =
                            IconToggleButtonShapes(
                                shape = CircleShape,
                                checkedShape = MaterialTheme.shapes.small,
                                pressedShape = MaterialTheme.shapes.extraSmall,
                            ),
                        onCheckedChange = { onAction(HabitsAction.OnToggleEditState(it)) },
                        enabled = state.habitsWithAnalytics.isNotEmpty(),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.reorder),
                            contentDescription = null,
                        )
                    }
                }
            }
        },
    )
}
