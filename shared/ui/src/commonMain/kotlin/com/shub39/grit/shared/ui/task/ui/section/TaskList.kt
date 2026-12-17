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

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.IconToggleButtonShapes
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shub39.grit.core.tasks.Category
import com.shub39.grit.core.tasks.CategoryColors
import com.shub39.grit.core.tasks.SubTask
import com.shub39.grit.core.tasks.Task
import com.shub39.grit.shared.ui.LocalWindowSizeClass
import com.shub39.grit.shared.ui.WindowSize.Companion.getDialogMaxHeight
import com.shub39.grit.shared.ui.WindowSize.Companion.isWidthCompact
import com.shub39.grit.shared.ui.WindowSize.Companion.isWidthExpanded
import com.shub39.grit.shared.ui.components.CompletionConfetti
import com.shub39.grit.shared.ui.components.Empty
import com.shub39.grit.shared.ui.components.ExpressiveTopBar
import com.shub39.grit.shared.ui.components.ExpressiveTopBarStyle
import com.shub39.grit.shared.ui.components.GritDialog
import com.shub39.grit.shared.ui.components.LazierBlur
import com.shub39.grit.shared.ui.components.LazierColumn
import com.shub39.grit.shared.ui.components.LazierDefaults
import com.shub39.grit.shared.ui.components.LazierGrid
import com.shub39.grit.shared.ui.components.PageFill
import com.shub39.grit.shared.ui.components.detachedItemShape
import com.shub39.grit.shared.ui.components.endItemShape
import com.shub39.grit.shared.ui.components.leadingItemShape
import com.shub39.grit.shared.ui.components.middleItemShape
import com.shub39.grit.shared.ui.task.TaskAction
import com.shub39.grit.shared.ui.task.TaskState
import com.shub39.grit.shared.ui.task.ui.component.CategoryUpsertSheet
import com.shub39.grit.shared.ui.task.ui.component.SubTaskUpsertSheet
import com.shub39.grit.shared.ui.task.ui.component.SubTasksFeaturePreview
import com.shub39.grit.shared.ui.task.ui.component.TaskCard
import com.shub39.grit.shared.ui.task.ui.component.TaskUpsertSheet
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import com.shub39.grit.shared.ui.theme.flexFontRounded
import grit.shared.ui.generated.resources.*
import grit.shared.ui.generated.resources.add
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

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

        // SideEffect rather than LaunchedEffect: this is a synchronous state reset that only needs
        // to
        // run after composition, not a coroutine. Writing the same value again is a no-op.
        SideEffect {
            if (!windowSizeClass.isWidthCompact()) {
                editState = false
            }
        }

        var showTaskUpsertSheet: ShowTaskUpsertSheet? by retain { mutableStateOf(null) }
        var showSubTaskUpsertSheet: ShowSubTaskUpsertSheet? by retain { mutableStateOf(null) }

        // Hoisted out of the two content views so the bar can be gated on real scrollability.
        val lazyListState = rememberLazyListState()
        val gridState = rememberLazyStaggeredGridState()
        // Only one of the two containers is on screen for a given window size, and the idle one
        // reports no scroll range, so this gates on whichever list is actually visible.
        // `canScroll` keeps the bar inert on a list that is too short to move; the
        // `ScrollableState`
        // overload also picks the non-legacy behaviour, which does not apply the scroll delta to
        // the bar twice.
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
        // `canScroll` turns the behaviour completely inert for a short list, so a bar that was
        // already collapsed when the list shrank below the viewport would never expand again.
        // Collected through snapshotFlow so the screen body does not read scroll state in
        // composition.
        LaunchedEffect(scrollBehavior) {
            snapshotFlow { listCanScroll() }
                .collect { canScrollNow ->
                    if (!canScrollNow) scrollBehavior.state.heightOffset = 0f
                }
        }
        // Switching category used to reset the scroll position implicitly, because each
        // AnimatedContent target owned its own LazyListState. The state is shared now, so the
        // reset has to be explicit.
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
                            // Allocated once for the whole row instead of once per item and no
                            // longer forces the row to depend on the whole TaskState.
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
                        modifier = Modifier.padding(bottom = LazierDefaults.navBarClearance()),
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
            // Remembered so the list is not reallocated and re-compared on every recomposition.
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

@Composable
private fun TaskListTopBar(
    state: TaskState,
    scrollBehavior: TopAppBarScrollBehavior,
    isReorderMode: Boolean,
    onReorderToggle: (Boolean) -> Unit,
    onDeleteClick: () -> Unit,
    isExpanded: Boolean,
    bottomContent: @Composable () -> Unit,
) {
    ExpressiveTopBar(
        style = ExpressiveTopBarStyle.LargeFlexible,
        scrollBehavior = scrollBehavior,
        bottomContent = bottomContent,
        title = { Text(text = stringResource(Res.string.tasks), fontFamily = flexFontEmphasis()) },
        subtitle = {
            Text(
                text = "${state.completedTasks.size} " + stringResource(Res.string.items_completed),
                fontFamily = flexFontRounded(),
            )
        },
        actions = {
            val motionScheme = MaterialTheme.motionScheme
            AnimatedVisibility(
                visible = state.completedTasks.isNotEmpty(),
                enter = fadeIn(motionScheme.fastEffectsSpec()),
                exit = fadeOut(motionScheme.fastEffectsSpec()),
            ) {
                OutlinedIconButton(
                    onClick = onDeleteClick,
                    shapes =
                        IconButtonShapes(
                            shape = CircleShape,
                            pressedShape = MaterialTheme.shapes.small,
                        ),
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.delete),
                        contentDescription = null,
                    )
                }
            }

            AnimatedVisibility(
                visible = state.tasks.values.isNotEmpty() && !isExpanded,
                enter = fadeIn(motionScheme.fastEffectsSpec()),
                exit = fadeOut(motionScheme.fastEffectsSpec()),
            ) {
                FilledTonalIconToggleButton(
                    checked = isReorderMode,
                    shapes =
                        IconToggleButtonShapes(
                            shape = CircleShape,
                            checkedShape = MaterialTheme.shapes.small,
                            pressedShape = MaterialTheme.shapes.extraSmall,
                        ),
                    onCheckedChange = onReorderToggle,
                    enabled = !state.tasks[state.currentCategory].isNullOrEmpty(),
                ) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.reorder),
                        contentDescription = null,
                    )
                }
            }
        },
    )
}

@Composable
private fun CategorySelector(
    categories: List<Category>,
    selectedCategory: Category?,
    isReorderMode: Boolean,
    onAction: (TaskAction) -> Unit,
    onAddCategoryClick: () -> Unit,
    onEditCategoriesClick: () -> Unit,
    isExpanded: Boolean,
    onReorderModeChange: (Boolean) -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 16.dp),
    ) {
        if (!isExpanded) {
            items(items = categories, key = { it.id }, contentType = { "category" }) { category ->
                ToggleButton(
                    checked = category == selectedCategory,
                    onCheckedChange = {
                        onAction(TaskAction.ChangeCategory(category))
                        onReorderModeChange(false)
                    },
                ) {
                    Text(text = category.name)
                }
            }
            item {
                Spacer(modifier = Modifier.width(4.dp))
                FilledTonalIconButton(onClick = onAddCategoryClick, enabled = !isReorderMode) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.add),
                        contentDescription = "Add Category",
                    )
                }
                FilledTonalIconButton(onClick = onEditCategoriesClick, enabled = !isReorderMode) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.edit),
                        contentDescription = "Edit Categories",
                    )
                }
            }
        } else {
            item {
                FilledTonalButton(onClick = onAddCategoryClick, enabled = !isReorderMode) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.add),
                        contentDescription = "Add Category",
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(text = stringResource(Res.string.add_category))
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(onClick = onEditCategoriesClick, enabled = !isReorderMode) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.edit),
                        contentDescription = "Edit Categories",
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(text = stringResource(Res.string.edit_categories))
                }
            }
        }
    }
}

@Composable
private fun CompactTasksView(
    state: TaskState,
    lazyListState: LazyListState,
    isReorderMode: Boolean,
    onAction: (TaskAction) -> Unit,
    onEditTask: (Task) -> Unit,
    onShowSubTasksSheet: (ShowSubTaskUpsertSheet) -> Unit,
    contentPadding: PaddingValues,
) {
    val motionScheme = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = state.currentCategory?.id,
        transitionSpec = {
            fadeIn(motionScheme.fastEffectsSpec()) togetherWith
                fadeOut(motionScheme.fastEffectsSpec())
        },
        modifier = Modifier.fillMaxSize(),
    ) { categoryId ->
        val category = state.tasks.keys.firstOrNull { it.id == categoryId }
        if (category != null) {
            // The list is derived straight from state. Only the permutation produced by a drag is
            // held in state, so the previous implementation's `remember(state.tasks.values)` -
            // which allocated a values view and ran an O(n) structural equality check on every
            // recomposition - and the redundant `mutableStateOf` wrapper are both gone.
            val visibleTasks =
                state.tasks[category].orEmpty().let {
                    if (state.reorderTasks) it.filter { task -> !task.task.status } else it
                }
            var dragOrder by remember(categoryId) { mutableStateOf<List<Long>?>(null) }
            val reorderableTasks =
                dragOrder?.let { order ->
                    val byId = visibleTasks.associateBy { it.task.id }
                    val ordered = order.mapNotNull { byId[it] }
                    val orderedIds = ordered.mapTo(mutableSetOf()) { it.task.id }
                    ordered + visibleTasks.filterNot { it.task.id in orderedIds }
                } ?: visibleTasks

            // The onMove lambda can outlive the composition that created it, so the seed list is
            // read through `rememberUpdatedState` instead of being captured by value.
            val currentVisibleTasks by rememberUpdatedState(visibleTasks)
            val reorderableListState =
                rememberReorderableLazyListState(lazyListState) { from, to ->
                    val current = dragOrder ?: currentVisibleTasks.map { it.task.id }
                    dragOrder =
                        current.toMutableList().apply { add(to.index, removeAt(from.index)) }
                }
            LazierColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                contentPadding = contentPadding,
                blur = LazierBlur.Top,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                itemsIndexed(
                    items = reorderableTasks,
                    key = { _, it -> it.task.id },
                    contentType = { _, _ -> "task" },
                ) { index, taskWithSubTasks ->
                    ReorderableItem(reorderableListState, key = taskWithSubTasks.task.id) {
                        val cardShape =
                            when {
                                reorderableTasks.size == 1 -> RoundedCornerShape(20.dp)
                                index == 0 ->
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = 4.dp,
                                        bottomEnd = 4.dp,
                                    )

                                index == reorderableTasks.size - 1 ->
                                    RoundedCornerShape(
                                        topStart = 4.dp,
                                        topEnd = 4.dp,
                                        bottomStart = 20.dp,
                                        bottomEnd = 20.dp,
                                    )

                                else -> RoundedCornerShape(4.dp)
                            }

                        TaskCard(
                            taskWithSubTasks = taskWithSubTasks,
                            dragState = isReorderMode,
                            reorderIcon = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.drag_indicator),
                                    contentDescription = "Drag",
                                    modifier =
                                        Modifier.draggableHandle(
                                            onDragStopped = {
                                                onAction(
                                                    TaskAction.ReorderTasks(
                                                        reorderableTasks.mapIndexed { i, t ->
                                                            i to t.task
                                                        }
                                                    )
                                                )
                                            }
                                        ),
                                )
                            },
                            is24Hr = state.is24Hour,
                            shape = cardShape,
                            onUpdateStatus = {
                                when (it) {
                                    TaskStatus -> {
                                        if (!isReorderMode) {
                                            val updatedTask =
                                                taskWithSubTasks.task.copy(
                                                    status = !taskWithSubTasks.task.status
                                                )

                                            onAction(TaskAction.UpsertTask(updatedTask))
                                        }
                                    }

                                    is SubTaskStatus -> {
                                        onAction(
                                            TaskAction.UpsertSubTask(
                                                it.subTask.copy(status = !it.subTask.status)
                                            )
                                        )
                                    }
                                }
                            },
                            onEdit = {
                                if (!isReorderMode && !taskWithSubTasks.task.status) {
                                    onEditTask(taskWithSubTasks.task)
                                }
                            },
                            onShowSubTasksSheet = onShowSubTasksSheet,
                        )
                    }
                }

                if (state.reorderTasks) {
                    val completedTasks =
                        (state.tasks[category] ?: emptyList()).filter { it.task.status }

                    if (reorderableTasks.isNotEmpty()) {
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                    itemsIndexed(
                        items = completedTasks,
                        // A Long key hashes cheaper than the String key used before. It stays
                        // unique because the two sections are disjoint: `reorderableTasks` only
                        // holds incomplete tasks while this one only holds completed ones.
                        key = { _, it -> it.task.id },
                        contentType = { _, _ -> "completed_task" },
                    ) { index, taskWithSubTasks ->
                        val cardShape =
                            when {
                                completedTasks.size == 1 -> RoundedCornerShape(20.dp)
                                index == 0 ->
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = 4.dp,
                                        bottomEnd = 4.dp,
                                    )

                                index == completedTasks.size - 1 ->
                                    RoundedCornerShape(
                                        topStart = 4.dp,
                                        topEnd = 4.dp,
                                        bottomStart = 20.dp,
                                        bottomEnd = 20.dp,
                                    )

                                else -> RoundedCornerShape(4.dp)
                            }

                        TaskCard(
                            taskWithSubTasks = taskWithSubTasks,
                            dragState = false,
                            reorderIcon = {},
                            is24Hr = state.is24Hour,
                            shape = cardShape,
                            onUpdateStatus = {
                                when (it) {
                                    TaskStatus -> {
                                        if (!isReorderMode) {
                                            val updatedTask =
                                                taskWithSubTasks.task.copy(
                                                    status = !taskWithSubTasks.task.status
                                                )

                                            onAction(TaskAction.UpsertTask(updatedTask))
                                        }
                                    }

                                    is SubTaskStatus -> {
                                        onAction(
                                            TaskAction.UpsertSubTask(
                                                it.subTask.copy(status = !it.subTask.status)
                                            )
                                        )
                                    }
                                }
                            },
                            onEdit = {},
                            onShowSubTasksSheet = onShowSubTasksSheet,
                        )
                    }
                }

                if (reorderableTasks.isEmpty()) {
                    item { Empty(modifier = Modifier.padding(top = 150.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ExpandedTasksView(
    state: TaskState,
    gridState: LazyStaggeredGridState,
    onAction: (TaskAction) -> Unit,
    onEditTask: (Task) -> Unit,
    onShowSubTasksSheet: (ShowSubTaskUpsertSheet) -> Unit,
    contentPadding: PaddingValues,
) {
    val tasksAndCategories = state.tasks.toList()

    LazierGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 350.dp),
        state = gridState,
        contentPadding = contentPadding,
        verticalItemSpacing = 8.dp,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(items = tasksAndCategories, key = { it.first.id }, contentType = { "category" }) {
            (category, groups) ->
            val displayTasks = if (state.reorderTasks) groups.filter { !it.task.status } else groups
            var showReorderDialog by remember { mutableStateOf(false) }

            Surface(
                color = colorScheme.surfaceContainer,
                shape = RoundedCornerShape(28.dp),
                modifier =
                    Modifier.widthIn(max = 350.dp)
                        .heightIn(max = 1000.dp)
                        .animateContentSize(
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                        ),
            ) {
                // A plain scrolling Column instead of a LazyColumn nested inside a lazy grid
                // item: the category card holds a handful of tasks, so virtualising them again
                // only added prefetch and subcomposition overhead, and `animateContentSize`
                // relaid out the whole nested lazy list on every animation frame.
                Column(
                    modifier =
                        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(end = 8.dp).weight(1f),
                        )

                        FilledTonalIconToggleButton(
                            checked = showReorderDialog,
                            onCheckedChange = { showReorderDialog = it },
                            enabled = displayTasks.size > 1,
                        ) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.reorder),
                                contentDescription = null,
                            )
                        }
                    }

                    displayTasks.forEachIndexed { index, taskWithSubTasks ->
                        val cardShape =
                            when {
                                displayTasks.size == 1 -> RoundedCornerShape(20.dp)
                                index == 0 ->
                                    RoundedCornerShape(
                                        topStart = 20.dp,
                                        topEnd = 20.dp,
                                        bottomStart = 4.dp,
                                        bottomEnd = 4.dp,
                                    )

                                index == displayTasks.size - 1 ->
                                    RoundedCornerShape(
                                        topStart = 4.dp,
                                        topEnd = 4.dp,
                                        bottomStart = 20.dp,
                                        bottomEnd = 20.dp,
                                    )

                                else -> RoundedCornerShape(4.dp)
                            }

                        TaskCard(
                            taskWithSubTasks = taskWithSubTasks,
                            dragState = false,
                            reorderIcon = {},
                            is24Hr = state.is24Hour,
                            shape = cardShape,
                            onUpdateStatus = {
                                when (it) {
                                    TaskStatus -> {
                                        val updatedTask =
                                            taskWithSubTasks.task.copy(
                                                status = !taskWithSubTasks.task.status
                                            )

                                        onAction(TaskAction.UpsertTask(updatedTask))
                                    }

                                    is SubTaskStatus -> {
                                        onAction(
                                            TaskAction.UpsertSubTask(
                                                it.subTask.copy(status = !it.subTask.status)
                                            )
                                        )
                                    }
                                }
                            },
                            onEdit = {
                                if (!taskWithSubTasks.task.status) {
                                    onEditTask(taskWithSubTasks.task)
                                }
                            },
                            onShowSubTasksSheet = onShowSubTasksSheet,
                        )
                    }

                    if (state.reorderTasks) {
                        val completedTasks = groups.filter { it.task.status }

                        if (completedTasks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        completedTasks.forEachIndexed { index, taskWithSubtasks ->
                            val cardShape =
                                when {
                                    completedTasks.size == 1 -> RoundedCornerShape(20.dp)
                                    index == 0 ->
                                        RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = 4.dp,
                                            bottomEnd = 4.dp,
                                        )

                                    index == completedTasks.size - 1 ->
                                        RoundedCornerShape(
                                            topStart = 4.dp,
                                            topEnd = 4.dp,
                                            bottomStart = 20.dp,
                                            bottomEnd = 20.dp,
                                        )

                                    else -> RoundedCornerShape(4.dp)
                                }

                            TaskCard(
                                taskWithSubTasks = taskWithSubtasks,
                                dragState = false,
                                reorderIcon = {},
                                is24Hr = state.is24Hour,
                                shape = cardShape,
                                onUpdateStatus = {
                                    when (it) {
                                        TaskStatus -> {
                                            val updatedTask =
                                                taskWithSubtasks.task.copy(
                                                    status = !taskWithSubtasks.task.status
                                                )

                                            onAction(TaskAction.UpsertTask(updatedTask))
                                        }

                                        is SubTaskStatus -> {
                                            onAction(
                                                TaskAction.UpsertSubTask(
                                                    it.subTask.copy(status = !it.subTask.status)
                                                )
                                            )
                                        }
                                    }
                                },
                                onEdit = {
                                    if (!taskWithSubtasks.task.status) {
                                        onEditTask(taskWithSubtasks.task)
                                    }
                                },
                                onShowSubTasksSheet = onShowSubTasksSheet,
                            )
                        }
                    }
                    if (groups.isEmpty()) {
                        Empty(modifier = Modifier.padding(32.dp))
                    }
                }
            }

            if (showReorderDialog) {
                GritDialog(onDismissRequest = { showReorderDialog = false }, padding = 0.dp) {
                    val windowSizeClass = LocalWindowSizeClass.current
                    var reorderableTasks = remember { displayTasks }

                    val listState = rememberLazyListState()
                    val reorderableListState =
                        rememberReorderableLazyListState(listState) { from, to ->
                            reorderableTasks =
                                reorderableTasks.toMutableList().apply {
                                    add(to.index, removeAt(from.index))
                                }

                            onAction(
                                TaskAction.ReorderTasks(
                                    reorderableTasks.mapIndexed { index, taskWithSubtasks ->
                                        index to taskWithSubtasks.task
                                    }
                                )
                            )
                        }

                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .heightIn(max = windowSizeClass.getDialogMaxHeight())
                                .padding(top = 16.dp, start = 16.dp, end = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier =
                                Modifier.size(48.dp)
                                    .background(
                                        color = colorScheme.primaryContainer,
                                        shape = MaterialShapes.Pill.toShape(),
                                    ),
                        ) {
                            Icon(
                                imageVector = vectorResource(Res.drawable.reorder),
                                contentDescription = null,
                                tint = colorScheme.onPrimaryContainer,
                            )
                        }

                        Text(
                            text = stringResource(Res.string.reorder_tasks),
                            style =
                                MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = flexFontEmphasis()
                                ),
                        )

                        LazyColumn(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                            state = listState,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                        ) {
                            itemsIndexed(
                                items = reorderableTasks,
                                key = { _, it -> it.task.id },
                                contentType = { _, _ -> "reorder_task" },
                            ) { index, taskWithSubTasks ->
                                ReorderableItem(
                                    reorderableListState,
                                    key = taskWithSubTasks.task.id,
                                ) {
                                    val shape =
                                        when {
                                            reorderableTasks.size == 1 -> detachedItemShape()
                                            index == 0 -> leadingItemShape()
                                            index == reorderableTasks.size - 1 -> endItemShape()
                                            else -> middleItemShape()
                                        }

                                    ListItem(
                                        modifier = Modifier.clip(shape),
                                        colors =
                                            ListItemDefaults.colors(
                                                containerColor = colorScheme.surfaceContainerHigh
                                            ),
                                        content = {
                                            Text(
                                                text = taskWithSubTasks.task.title,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        trailingContent = {
                                            Icon(
                                                imageVector =
                                                    vectorResource(Res.drawable.drag_indicator),
                                                contentDescription = null,
                                                modifier =
                                                    Modifier.padding(horizontal = 8.dp)
                                                        .draggableHandle(),
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteTasksDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    GritDialog(onDismissRequest = onDismiss) {
        Column {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier.size(48.dp)
                        .background(
                            color = colorScheme.primaryContainer,
                            shape = MaterialShapes.Pill.toShape(),
                        ),
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.warning),
                    contentDescription = "Warning",
                    tint = colorScheme.onPrimaryContainer,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.delete),
                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = flexFontEmphasis()),
            )
            Text(
                text = stringResource(Res.string.delete_tasks),
                style = MaterialTheme.typography.bodyLarge,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    onClick = onDismiss,
                    shapes =
                        ButtonShapes(
                            shape = MaterialTheme.shapes.extraLarge,
                            pressedShape = MaterialTheme.shapes.small,
                        ),
                ) {
                    Text(stringResource(Res.string.cancel))
                }

                TextButton(
                    onClick = onConfirm,
                    shapes =
                        ButtonShapes(
                            shape = MaterialTheme.shapes.extraLarge,
                            pressedShape = MaterialTheme.shapes.small,
                        ),
                ) {
                    Text(stringResource(Res.string.delete))
                }
            }
        }
    }
}
