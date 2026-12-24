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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shub39.grit.core.tasks.Task
import com.shub39.grit.shared.ui.components.Empty
import com.shub39.grit.shared.ui.components.pageContentPadding
import com.shub39.grit.shared.ui.task.TaskAction
import com.shub39.grit.shared.ui.task.TaskState
import com.shub39.grit.shared.ui.task.ui.component.TaskCard
import com.shub39.grit.shared.ui.task.ui.component.taskCardShape
import com.shub39.grit.shared.ui.task.ui.section.UpdateStatusTarget.SubTaskStatus
import com.shub39.grit.shared.ui.task.ui.section.UpdateStatusTarget.TaskStatus
import grit.shared.ui.generated.resources.Res
import grit.shared.ui.generated.resources.drag_indicator
import org.jetbrains.compose.resources.vectorResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
internal fun CompactTasksView(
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

            val currentVisibleTasks by rememberUpdatedState(visibleTasks)
            val reorderableListState =
                rememberReorderableLazyListState(lazyListState) { from, to ->
                    val current = dragOrder ?: currentVisibleTasks.map { it.task.id }
                    dragOrder =
                        current.toMutableList().apply { add(to.index, removeAt(from.index)) }
                }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                contentPadding = pageContentPadding(contentPadding),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                itemsIndexed(
                    items = reorderableTasks,
                    key = { _, it -> it.task.id },
                    contentType = { _, _ -> "task" },
                ) { index, taskWithSubTasks ->
                    ReorderableItem(reorderableListState, key = taskWithSubTasks.task.id) {
                        val cardShape = taskCardShape(index, reorderableTasks.size)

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
                        key = { _, it -> it.task.id },
                        contentType = { _, _ -> "completed_task" },
                    ) { index, taskWithSubTasks ->
                        val cardShape = taskCardShape(index, completedTasks.size)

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
