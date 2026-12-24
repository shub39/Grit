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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.shub39.grit.shared.ui.habit.HabitFilter
import com.shub39.grit.shared.ui.habit.HabitState
import com.shub39.grit.shared.ui.habit.HabitsAction
import grit.shared.ui.generated.resources.Res
import grit.shared.ui.generated.resources.add
import grit.shared.ui.generated.resources.all
import grit.shared.ui.generated.resources.edit
import grit.shared.ui.generated.resources.today
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun HabitCategorySelector(
    state: HabitState,
    onAction: (HabitsAction) -> Unit,
    enabled: Boolean,
    onAddCategoryClick: () -> Unit,
    onEditCategoriesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 16.dp),
    ) {
        item {
            ToggleButton(
                checked = state.selectedFilter == HabitFilter.Today,
                onCheckedChange = { onAction(HabitsAction.ChangeFilter(HabitFilter.Today)) },
                enabled = enabled,
            ) {
                Text(text = stringResource(Res.string.today))
            }
        }

        item {
            ToggleButton(
                checked = state.selectedFilter == HabitFilter.All,
                onCheckedChange = { onAction(HabitsAction.ChangeFilter(HabitFilter.All)) },
                enabled = enabled,
            ) {
                Text(text = stringResource(Res.string.all))
            }
        }

        items(items = state.habitCategories, key = { it.id }, contentType = { "category" }) {
            category ->
            ToggleButton(
                checked = state.selectedFilter == HabitFilter.Category(category.id),
                onCheckedChange = {
                    onAction(HabitsAction.ChangeFilter(HabitFilter.Category(category.id)))
                },
                enabled = enabled,
            ) {
                Text(text = category.name)
            }
        }

        item {
            Spacer(modifier = Modifier.width(4.dp))
            FilledTonalIconButton(onClick = onAddCategoryClick, enabled = enabled) {
                Icon(
                    imageVector = vectorResource(Res.drawable.add),
                    contentDescription = "Add Category",
                )
            }
            if (state.habitCategories.isNotEmpty()) {
                FilledTonalIconButton(onClick = onEditCategoriesClick, enabled = enabled) {
                    Icon(
                        imageVector = vectorResource(Res.drawable.edit),
                        contentDescription = "Edit Categories",
                    )
                }
            }
        }
    }
}
