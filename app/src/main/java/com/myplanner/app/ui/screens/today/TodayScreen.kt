package com.myplanner.app.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myplanner.app.data.models.Reminder
import com.myplanner.app.data.models.Schedule
import com.myplanner.app.ui.AppViewModelProvider
import com.myplanner.app.ui.components.EmptyHint
import com.myplanner.app.ui.components.PlannerTopBar
import com.myplanner.app.ui.components.ReminderDialog
import com.myplanner.app.ui.components.ScheduleDialog
import com.myplanner.app.ui.components.SectionCard
import com.myplanner.app.ui.components.SectionHeader
import com.myplanner.app.ui.components.TaskRow
import com.myplanner.app.util.DateUtils

/** Remembers which dialog is open. `item == null` means "add new". */
private data class ScheduleDialogState(val item: Schedule?)

private data class ReminderDialogState(val item: Reminder?)

@Composable
fun TodayScreen(
    onOpenSettings: () -> Unit,
    onOpenNotebook: () -> Unit,
    viewModel: TodayViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    // collectAsStateWithLifecycle turns the ViewModel's StateFlow into Compose state:
    // when the data changes, this function runs again and the screen redraws.
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var scheduleDialog by remember { mutableStateOf<ScheduleDialogState?>(null) }
    var reminderDialog by remember { mutableStateOf<ReminderDialogState?>(null) }

    Scaffold(
        topBar = { PlannerTopBar(title = "", onSettings = onOpenSettings) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding(), bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(Modifier.padding(horizontal = 4.dp)) {
                    Text("${state.greeting}, ${state.name}", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        state.dateLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item { ProgressCard(percent = state.percent, done = state.doneCount, total = state.totalCount) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val cs = MaterialTheme.colorScheme
                    StatCard(
                        icon = Icons.Filled.Notifications,
                        value = "${state.remindersDone} / ${state.reminders.size}",
                        label = "Reminders",
                        container = cs.secondaryContainer,
                        content = cs.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        icon = Icons.Filled.Create,
                        value = "${state.notesToday}",
                        label = "Notes",
                        container = cs.tertiaryContainer,
                        content = cs.onTertiaryContainer,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenNotebook,
                    )
                    StatCard(
                        icon = Icons.Filled.Star,
                        value = if (state.streak == 1) "1 day" else "${state.streak} days",
                        label = "Streak",
                        container = cs.surfaceContainerHigh,
                        content = cs.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item { SectionHeader("Today's schedule", onAdd = { scheduleDialog = ScheduleDialogState(null) }) }
            item {
                SectionCard {
                    if (state.schedule.isEmpty()) {
                        EmptyHint("Nothing scheduled today. Tap + to add something.")
                    } else {
                        state.schedule.forEach { row ->
                            TaskRow(
                                title = row.item.title,
                                subtitle = listOf(DateUtils.time12(row.item.time), row.item.note).filter { it.isNotBlank() }.joinToString(" · "),
                                checked = row.done,
                                onToggle = { viewModel.setSchedule(row.item.id, !row.done) },
                                onEdit = { scheduleDialog = ScheduleDialogState(row.item) },
                                onDelete = { viewModel.deleteSchedule(row.item.id) },
                            )
                        }
                    }
                }
            }
            item { SectionHeader("Reminders", onAdd = { reminderDialog = ReminderDialogState(null) }) }
            item {
                SectionCard {
                    if (state.reminders.isEmpty()) {
                        EmptyHint("No reminders for today. Tap + to add one.")
                    } else {
                        state.reminders.forEach { reminder ->
                            TaskRow(
                                title = reminder.title,
                                subtitle = DateUtils.time12(reminder.time),
                                checked = reminder.done,
                                onToggle = { viewModel.setReminderDone(reminder, !reminder.done) },
                                onEdit = { reminderDialog = ReminderDialogState(reminder) },
                                onDelete = { viewModel.deleteReminder(reminder.id) },
                            )
                        }
                    }
                }
            }
        }
    }

    scheduleDialog?.let { dialog ->
        ScheduleDialog(
            item = dialog.item,
            defaultDays = DateUtils.ALL_DAYS,
            onSave = { viewModel.saveSchedule(it); scheduleDialog = null },
            onDismiss = { scheduleDialog = null },
        )
    }
    reminderDialog?.let { dialog ->
        ReminderDialog(
            item = dialog.item,
            defaultDate = DateUtils.today().toString(),
            onSave = { viewModel.saveReminder(it); reminderDialog = null },
            onDismiss = { reminderDialog = null },
        )
    }
}

/** The big rounded progress card. The round and tilted shapes are just coloured boxes layered on top of each other. */
@Composable
private fun ProgressCard(percent: Int, done: Int, total: Int) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(40.dp))
            .background(cs.primaryContainer),
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 30.dp, y = (-40).dp)
                .size(170.dp)
                .clip(CircleShape)
                .background(cs.primary),
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-56).dp, y = 34.dp)
                .size(96.dp)
                .rotate(18f)
                .clip(RoundedCornerShape(28.dp))
                .background(cs.tertiaryContainer),
        )
        Column(Modifier.padding(24.dp)) {
            Text("Today's progress", style = MaterialTheme.typography.labelLarge, color = cs.onPrimaryContainer)
            Text(
                "$percent%",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Medium,
                color = cs.onPrimaryContainer,
            )
            Text(
                if (total == 0) "Nothing planned yet" else "$done of $total tasks done",
                style = MaterialTheme.typography.bodyLarge,
                color = cs.onPrimaryContainer,
            )
        }
    }
}

/** A small square card with an icon, a number and a label. */
@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = CardDefaults.cardColors(containerColor = container, contentColor = content)
    val shape = RoundedCornerShape(20.dp)
    val body: @Composable () -> Unit = {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
    if (onClick != null) Card(onClick = onClick, modifier = modifier, shape = shape, colors = colors) { body() }
    else Card(modifier = modifier, shape = shape, colors = colors) { body() }
}
