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
package com.shub39.grit.shared.ui.task.ui.section

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.shub39.grit.core.tasks.Category
import com.shub39.grit.core.tasks.CategoryColors
import com.shub39.grit.core.tasks.SubTask
import com.shub39.grit.core.tasks.Task
import com.shub39.grit.shared.ui.LocalWindowSizeClass
import com.shub39.grit.shared.ui.components.CompletionConfetti
import com.shub39.grit.shared.ui.components.PageFill
import com.shub39.grit.shared.ui.components.pageNavBarClearance
import com.shub39.grit.shared.ui.isWidthCompact
import com.shub39.grit.shared.ui.isWidthExpanded
import com.shub39.grit.shared.ui.task.TaskAction
import com.shub39.grit.shared.ui.task.TaskState
import com.shub39.grit.shared.ui.task.ui.component.CategoryUpsertSheet
import com.shub39.grit.shared.ui.task.ui.component.SubTaskUpsertSheet
import com.shub39.grit.shared.ui.task.ui.component.SubTasksFeaturePreview
import com.shub39.grit.shared.ui.task.ui.component.TaskUpsertSheet
import grit.shared.ui.generated.resources.Res
import grit.shared.ui.generated.resources.add
import grit.shared.ui.generated.resources.add_task
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface ShowTaskUpsertSheet {
    data object Add : ShowTaskUpsertSheet

    data class Edit(val task: Task) : ShowTaskUpsertSheet
}

sealed interface ShowSubTaskUpsertSheet {
    data class Add(val parentTask: Task) : ShowSubTaskUpsertSheet

    data class Edit(val subTask: SubTask) : ShowSubTaskUpsertSheet
}

sealed interface UpdateStatusTarget {
    data object TaskStatus : UpdateStatusTarget

    data class SubTaskStatus(val subTask: SubTask) : UpdateStatusTarget
}

@Composable
fun TaskList(
    modifier: Modifier = Modifier,
    isPlusUser: Boolean,
    onOpenPaywall: () -> Unit,
    state: TaskState,
    onAction: (TaskAction) -> Unit,
    onEditCategories: () -> Unit,
) =
    PageFill(modifier = modifier) {
        val windowSizeClass = LocalWindowSizeClass.current

        var showCategoryAddSheet by rememberSaveable { mutableStateOf(false) }
        var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
        var editState by rememberSaveable { mutableStateOf(false) }
        var showSubTasksFeaturePreview by rememberSaveable { mutableStateOf(false) }

        SideEffect {
            if (!windowSizeClass.isWidthCompact()) {
                editState = false
            }
        }

        var showTaskUpsertSheet: ShowTaskUpsertSheet? by retain { mutableStateOf(null) }
        var showSubTaskUpsertSheet: ShowSubTaskUpsertSheet? by retain { mutableStateOf(null) }

        val lazyListState = rememberLazyListState()
        val gridState = rememberLazyStaggeredGridState()
        val listCanScroll: () -> Boolean = {
            lazyListState.canScrollForward ||
                lazyListState.canScrollBackward ||
                gridState.canScrollForward ||
                gridState.canScrollBackward
        }
        val scrollBehavior =
            TopAppBarDefaults.enterAlwaysScrollBehavior(
                scrollableState = lazyListState,
                canScroll = listCanScroll,
            )
        LaunchedEffect(scrollBehavior) {
            snapshotFlow { listCanScroll() }
                .collect { canScrollNow ->
                    if (!canScrollNow) scrollBehavior.state.heightOffset = 0f
                }
        }
        LaunchedEffect(state.currentCategory) { lazyListState.scrollToItem(0) }
        val isFabVisible = state.currentCategory != null && !editState

        Scaffold(
            modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                TaskListTopBar(
                    state = state,
                    scrollBehavior = scrollBehavior,
                    isReorderMode = editState,
                    onReorderToggle = { editState = it },
                    onDeleteClick = { showDeleteDialog = true },
                    isExpanded = !windowSizeClass.isWidthCompact(),
                    bottomContent = {
                        CategorySelector(
                            categories = state.tasks.keys.toList(),
                            selectedCategory = state.currentCategory,
                            isReorderMode = editState,
                            onAction = onAction,
                            onAddCategoryClick = { showCategoryAddSheet = true },
                            onEditCategoriesClick = onEditCategories,
                            isExpanded = !windowSizeClass.isWidthCompact(),
                            onReorderModeChange = { editState = it },
                        )
                    },
                )
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = isFabVisible,
                    enter =
                        fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                            scaleIn(animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()),
                    exit =
                        fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                            scaleOut(animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()),
                    modifier = Modifier.navigationBarsPadding(),
                ) {
                    MediumFloatingActionButton(
                        onClick = { showTaskUpsertSheet = ShowTaskUpsertSheet.Add },
                        modifier = Modifier.padding(bottom = pageNavBarClearance()),
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary,
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.add),
                                contentDescription = null,
                                modifier =
                                    Modifier.size(FloatingActionButtonDefaults.MediumIconSize),
                            )
                            AnimatedVisibility(
                                visible =
                                    state.tasks[state.currentCategory].isNullOrEmpty() ||
                                        windowSizeClass.isWidthExpanded(),
                                enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()),
                                exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                            ) {
                                Text(
                                    text = stringResource(Res.string.add_task),
                                    modifier = Modifier.padding(start = 8.dp),
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButtonPosition =
                if (windowSizeClass.isWidthExpanded()) FabPosition.Start else FabPosition.End,
        ) { padding ->
            if (windowSizeClass.isWidthCompact()) {
                CompactTasksView(
                    state = state,
                    lazyListState = lazyListState,
                    isReorderMode = editState,
                    onAction = onAction,
                    onEditTask = { showTaskUpsertSheet = ShowTaskUpsertSheet.Edit(it) },
                    onShowSubTasksSheet = {
                        if (isPlusUser) {
                            showSubTaskUpsertSheet = it
                        } else {
                            showSubTasksFeaturePreview = true
                        }
                    },
                    contentPadding = padding,
                )
            } else {
                ExpandedTasksView(
                    state = state,
                    gridState = gridState,
                    onAction = onAction,
                    onEditTask = { showTaskUpsertSheet = ShowTaskUpsertSheet.Edit(it) },
                    onShowSubTasksSheet = {
                        if (isPlusUser) {
                            showSubTaskUpsertSheet = it
                        } else {
                            showSubTasksFeaturePreview = true
                        }
                    },
                    contentPadding = padding,
                )
            }
        }

        if (showDeleteDialog) {
            DeleteTasksDialog(
                onDismiss = { showDeleteDialog = false },
                onConfirm = {
                    onAction(TaskAction.DeleteTasks)
                    showDeleteDialog = false
                },
            )
        }

        if (showCategoryAddSheet) {
            CategoryUpsertSheet(
                onDismiss = { showCategoryAddSheet = false },
                category = Category(name = "", color = CategoryColors.GRAY.color),
                onUpsertCategory = {
                    onAction(TaskAction.AddCategory(it))
                    showCategoryAddSheet = false
                },
            )
        }

        showTaskUpsertSheet?.let { sheet ->
            if (state.currentCategory == null) return@let

            TaskUpsertSheet(
                task =
                    when (sheet) {
                        Add ->
                            Task(
                                categoryId = state.currentCategory.id,
                                title = "",
                                index = state.tasks[state.currentCategory]?.size ?: 0,
                                status = false,
                                reminder = null,
                            )
                        is Edit -> sheet.task
                    },
                categories = state.tasks.keys.toList(),
                onDismissRequest = { showTaskUpsertSheet = null },
                isEditSheet = sheet is ShowTaskUpsertSheet.Edit,
                is24Hr = state.is24Hour,
                onUpsert = {
                    onAction(TaskAction.UpsertTask(it))
                    showTaskUpsertSheet = null
                },
                onDelete = {
                    when (sheet) {
                        is Edit -> onAction(TaskAction.DeleteTask(sheet.task))
                        else -> {}
                    }
                    showTaskUpsertSheet = null
                },
            )
        }

        showSubTaskUpsertSheet?.let { sheet ->
            SubTaskUpsertSheet(
                subTask =
                    when (sheet) {
                        is Add -> SubTask(taskId = sheet.parentTask.id, title = "", status = false)
                        is Edit -> sheet.subTask
                    },
                isEditSheet = sheet is ShowSubTaskUpsertSheet.Edit,
                onDismissRequest = { showSubTaskUpsertSheet = null },
                is24Hr = state.is24Hour,
                onUpsert = {
                    onAction(TaskAction.UpsertSubTask(it))
                    showSubTaskUpsertSheet = null
                },
                onDelete = {
                    when (sheet) {
                        is Edit -> onAction(TaskAction.DeleteSubTask(sheet.subTask))
                        else -> {}
                    }
                    showSubTaskUpsertSheet = null
                },
            )
        }

        if (showSubTasksFeaturePreview) {
            SubTasksFeaturePreview(
                is24Hr = state.is24Hour,
                onOpenPaywall = {
                    onOpenPaywall()
                    showSubTasksFeaturePreview = false
                },
                onDismissRequest = { showSubTasksFeaturePreview = false },
            )
        }

        CompletionConfetti(
            completedIds =
                remember(state.completedTasks) { state.completedTasks.map { it.id }.toSet() },
            relevantIds =
                remember(state.tasks, state.currentCategory) {
                    state.tasks[state.currentCategory].orEmpty().map { it.task.id }.toSet()
                },
            isLoaded = state.tasks.isNotEmpty(),
            modifier = Modifier.fillMaxSize(),
        )
    }
