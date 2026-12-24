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
package com.shub39.grit.shared.ui.setting.ui.section

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import com.shub39.grit.core.settings.Sections
import com.shub39.grit.shared.ui.ContentMaxWidth
import com.shub39.grit.shared.ui.GritPreviewWrapper
import com.shub39.grit.shared.ui.LocalBiometricAuth
import com.shub39.grit.shared.ui.components.ExpressiveSwitch
import com.shub39.grit.shared.ui.components.ExpressiveTopBar
import com.shub39.grit.shared.ui.components.ExpressiveTopBarStyle
import com.shub39.grit.shared.ui.components.LazierColumn
import com.shub39.grit.shared.ui.components.PageFill
import com.shub39.grit.shared.ui.components.detachedItemShape
import com.shub39.grit.shared.ui.components.endItemShape
import com.shub39.grit.shared.ui.components.leadingItemShape
import com.shub39.grit.shared.ui.components.listItemColors
import com.shub39.grit.shared.ui.components.middleItemShape
import com.shub39.grit.shared.ui.setting.SettingsAction
import com.shub39.grit.shared.ui.setting.SettingsState
import com.shub39.grit.shared.ui.setting.ui.component.LocalePickerSheet
import com.shub39.grit.shared.ui.theme.flexFontEmphasis
import grit.shared.ui.generated.resources.*
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

/** Root settings page all roads start from here */
@Composable
fun RootPage(
    modifier: Modifier = Modifier,
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    onNavigateToLookAndFeel: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    onNavigateToChangelog: () -> Unit,
    onNavigateToAppInfo: () -> Unit,
) {
    var showLocalePicker by rememberSaveable { mutableStateOf(false) }
    var isAuthenticating by remember { mutableStateOf(false) }

    val authenticate = LocalBiometricAuth.current
    val scope = rememberCoroutineScope()

    val listState = rememberLazyListState()
    // The bar stays inert when the settings list is too short to scroll, and the
    // `ScrollableState` overload avoids the legacy behaviour that adds the scroll delta twice.
    val scrollBehavior =
        TopAppBarDefaults.enterAlwaysScrollBehavior(
            scrollableState = listState,
            canScroll = { listState.canScrollForward || listState.canScrollBackward },
        )
    // `canScroll` turns the behaviour completely inert for a short list, so a bar that was already
    // collapsed when the list shrank below the viewport would never expand again. Collected
    // through snapshotFlow so the screen body does not read scroll state in composition.
    LaunchedEffect(scrollBehavior) {
        snapshotFlow { listState.canScrollForward || listState.canScrollBackward }
            .collect { canScrollNow -> if (!canScrollNow) scrollBehavior.state.heightOffset = 0f }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ExpressiveTopBar(
                title = {
                    Text(
                        text = stringResource(Res.string.settings),
                        fontFamily = flexFontEmphasis(),
                    )
                },
                style = ExpressiveTopBarStyle.LargeFlexible,
                scrollBehavior = scrollBehavior,
                maxWidth = ContentMaxWidth,
            )
        },
    ) { padding ->
        PageFill {
            LazierColumn(
                modifier = Modifier.fillMaxHeight().widthIn(max = ContentMaxWidth),
                state = listState,
                contentPadding = padding,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Grit Plus
                item {
                    ListItem(
                        content = { Text(text = stringResource(Res.string.grit_plus)) },
                        colors = listItemColors(),
                        modifier =
                            Modifier.clip(detachedItemShape()).clickable { onNavigateToPaywall() },
                        trailingContent = {
                            Icon(
                                imageVector = vectorResource(Res.drawable.arrow_forward),
                                contentDescription = "Grit Plus",
                            )
                        },
                        leadingContent = {
                            Icon(
                                imageVector = vectorResource(Res.drawable.grit_icon),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                    )
                }

                // General settings
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ListItem(
                            content = {
                                Text(text = stringResource(Res.string.pause_notifications))
                            },
                            supportingContent = {
                                Text(text = stringResource(Res.string.pause_notifications_desc))
                            },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = state.pauseNotifications,
                                    onCheckedChange = {
                                        onAction(SettingsAction.ChangePauseNotifications(it))
                                    },
                                )
                            },
                            colors = listItemColors(),
                            modifier = Modifier.clip(leadingItemShape()),
                        )

                        ListItem(
                            content = { Text(text = stringResource(Res.string.reorder_tasks)) },
                            supportingContent = {
                                Text(text = stringResource(Res.string.reorder_tasks_desc))
                            },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = state.reorderTasks,
                                    onCheckedChange = {
                                        onAction(SettingsAction.ChangeReorderTasks(it))
                                    },
                                )
                            },
                            colors = listItemColors(),
                            modifier = Modifier.clip(middleItemShape()),
                        )

                        ListItem(
                            content = { Text(text = stringResource(Res.string.show_habits)) },
                            supportingContent = {
                                Text(text = stringResource(Res.string.show_habits_desc))
                            },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = state.startingPage == Sections.HABITS,
                                    onCheckedChange = {
                                        onAction(
                                            SettingsAction.ChangeStartingPage(
                                                if (it) Sections.HABITS else Sections.TASKS
                                            )
                                        )
                                    },
                                )
                            },
                            colors = listItemColors(),
                            modifier = Modifier.clip(middleItemShape()),
                        )

                        ListItem(
                            content = { Text(text = stringResource(Res.string.staring_day)) },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = state.startOfTheWeek == DayOfWeek.SUNDAY,
                                    onCheckedChange = {
                                        onAction(
                                            SettingsAction.ChangeStartOfTheWeek(
                                                if (it) DayOfWeek.SUNDAY else DayOfWeek.MONDAY
                                            )
                                        )
                                    },
                                )
                            },
                            colors = listItemColors(),
                            modifier = Modifier.clip(middleItemShape()),
                        )

                        if (state.isBiometricLockAvailable) {
                            ListItem(
                                content = {
                                    Text(text = stringResource(Res.string.biometric_lock))
                                },
                                supportingContent = {
                                    Text(text = stringResource(Res.string.biometric_lock_desc))
                                },
                                trailingContent = {
                                    ExpressiveSwitch(
                                        checked = state.isBiometricLockOn == true,
                                        enabled = !isAuthenticating,
                                        onCheckedChange = { checked ->
                                            scope.launch {
                                                isAuthenticating = true
                                                try {
                                                    if (authenticate()) {
                                                        onAction(
                                                            SettingsAction.ChangeBiometricLock(
                                                                checked
                                                            )
                                                        )
                                                    }
                                                } finally {
                                                    isAuthenticating = false
                                                }
                                            }
                                        },
                                    )
                                },
                                colors = listItemColors(),
                                modifier = Modifier.clip(middleItemShape()),
                            )
                        }

                        ListItem(
                            content = { Text(text = stringResource(Res.string.use_24Hr)) },
                            supportingContent = {
                                Text(text = stringResource(Res.string.use_24Hr_desc))
                            },
                            trailingContent = {
                                ExpressiveSwitch(
                                    checked = state.is24Hr,
                                    onCheckedChange = { onAction(SettingsAction.ChangeIs24Hr(it)) },
                                )
                            },
                            colors = listItemColors(),
                            modifier = Modifier.clip(endItemShape()),
                        )
                    }
                }

                // look and feel customizations
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ListItem(
                            modifier =
                                Modifier.clip(leadingItemShape()).clickable {
                                    onNavigateToLookAndFeel()
                                },
                            content = { Text(text = stringResource(Res.string.look_and_feel)) },
                            supportingContent = {
                                Text(text = stringResource(Res.string.look_and_feel_desc))
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.arrow_forward),
                                    contentDescription = "Navigate",
                                )
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.palette),
                                    contentDescription = "Navigate",
                                )
                            },
                            colors = listItemColors(),
                        )

                        ListItem(
                            modifier =
                                Modifier.clip(endItemShape()).clickable { onNavigateToBackup() },
                            colors = listItemColors(),
                            content = { Text(text = stringResource(Res.string.backup)) },
                            supportingContent = {
                                Text(text = stringResource(Res.string.backup_desc))
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.arrow_forward),
                                    contentDescription = "Navigate",
                                )
                            },
                            leadingContent = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.download),
                                    contentDescription = "Backup",
                                )
                            },
                        )
                    }
                }

                // Changelogs
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ListItem(
                            colors = listItemColors(),
                            leadingContent = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.info),
                                    contentDescription = null,
                                )
                            },
                            supportingContent = {
                                Text(text = "Grit ${state.currentVersion ?: "x.x.x"}")
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.arrow_forward),
                                    contentDescription = "Navigate",
                                )
                            },
                            content = { Text(text = stringResource(Res.string.about)) },
                            modifier =
                                Modifier.clip(leadingItemShape()).clickable {
                                    onNavigateToAppInfo()
                                },
                        )

                        ListItem(
                            colors = listItemColors(),
                            leadingContent = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.check_list),
                                    contentDescription = null,
                                )
                            },
                            trailingContent = {
                                Icon(
                                    imageVector = vectorResource(Res.drawable.arrow_forward),
                                    contentDescription = "Navigate",
                                )
                            },
                            content = { Text(text = stringResource(Res.string.changelog)) },
                            modifier =
                                Modifier.clip(endItemShape()).clickable { onNavigateToChangelog() },
                        )
                    }
                }

                // language picker
                languagePicker(onClick = { showLocalePicker = true })
            }
        }
    }

    if (showLocalePicker) {
        LocalePickerSheet(onDismissRequest = { showLocalePicker = false })
    }
}

expect fun LazyListScope.languagePicker(onClick: () -> Unit)

@PreviewWrapper(GritPreviewWrapper::class)
@PreviewLightDark
@Composable
private fun Preview() {
    RootPage(
        state = SettingsState(),
        onAction = {},
        onNavigateToLookAndFeel = {},
        onNavigateToBackup = {},
        onNavigateToPaywall = {},
        onNavigateToChangelog = {},
        onNavigateToAppInfo = {},
    )
}
