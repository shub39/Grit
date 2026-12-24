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

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shub39.grit.core.tasks.Task
import com.shub39.grit.shared.ui.LocalWindowSizeClass
import com.shub39.grit.shared.ui.components.Empty
import com.shub39.grit.shared.ui.components.GritDialog
import com.shub39.grit.shared.ui.components.detachedItemShape
import com.shub39.grit.shared.ui.components.endItemShape
import com.shub39.grit.shared.ui.components.leadingItemShape
import com.shub39.grit.shared.ui.components.middleItemShape
import com.shub39.grit.shared.ui.components.pageContentPadding
import com.shub39.grit.shared.ui.getDialogMaxHeight
import com.shub39.grit.shared.ui.task.TaskAction
import com.shub39.grit.shared.ui.task.TaskState
import com.shub39.grit.shared.ui.task.ui.component.TaskCard
import com.shub39.grit.shared.ui.task.ui.component.taskCardShape
import com.shub39.grit.shared.ui.task.ui.section.UpdateStatusTarget.SubTaskStatus
import com.shub39.grit.shared.ui.task.ui.section.UpdateStatusTarget.TaskStatus
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import grit.shared.ui.generated.resources.Res
import grit.shared.ui.generated.resources.drag_indicator
import grit.shared.ui.generated.resources.reorder
import grit.shared.ui.generated.resources.reorder_tasks
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
internal fun ExpandedTasksView(
    state: TaskState,
    gridState: LazyStaggeredGridState,
    onAction: (TaskAction) -> Unit,
    onEditTask: (Task) -> Unit,
    onShowSubTasksSheet: (ShowSubTaskUpsertSheet) -> Unit,
    contentPadding: PaddingValues,
) {
    val tasksAndCategories = state.tasks.toList()

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(minSize = 350.dp),
        state = gridState,
        contentPadding = pageContentPadding(contentPadding),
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
                        val cardShape = taskCardShape(index, displayTasks.size)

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
                            val cardShape = taskCardShape(index, completedTasks.size)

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
