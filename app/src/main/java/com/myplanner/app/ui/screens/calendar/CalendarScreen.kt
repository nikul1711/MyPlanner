package com.myplanner.app.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.myplanner.app.data.models.Reminder
import com.myplanner.app.data.models.Schedule
import com.myplanner.app.ui.AppViewModelProvider
import com.myplanner.app.ui.components.PlannerTopBar
import com.myplanner.app.ui.components.ReminderDialog
import com.myplanner.app.ui.components.ScheduleDialog
import com.myplanner.app.ui.components.TaskRow
import com.myplanner.app.util.DateUtils
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class ScheduleDialogState(val item: Schedule?)

private data class ReminderDialogState(val item: Reminder?)

@Composable
fun CalendarScreen(
    onOpenSettings: () -> Unit,
    onOpenNote: (noteId: String) -> Unit,
    onNewNote: (date: String) -> Unit,
    viewModel: CalendarViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var scheduleDialog by remember { mutableStateOf<ScheduleDialogState?>(null) }
    var reminderDialog by remember { mutableStateOf<ReminderDialogState?>(null) }

    Scaffold(
        topBar = { PlannerTopBar(title = "Calendar", onSettings = onOpenSettings) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            Modifier
                .padding(top = padding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MonthHeader(
                month = state.month,
                onPrevious = viewModel::previousMonth,
                onNext = viewModel::nextMonth,
                onToday = viewModel::goToToday,
            )
            MonthGrid(state = state, onSelect = viewModel::select)
            Legend()
            DayDetails(
                state = state,
                onToggleSchedule = viewModel::setSchedule,
                onEditSchedule = { scheduleDialog = ScheduleDialogState(it) },
                onDeleteSchedule = viewModel::deleteSchedule,
                onToggleReminder = viewModel::setReminderDone,
                onEditReminder = { reminderDialog = ReminderDialogState(it) },
                onDeleteReminder = viewModel::deleteReminder,
                onAddSchedule = { scheduleDialog = ScheduleDialogState(null) },
                onAddReminder = { reminderDialog = ReminderDialogState(null) },
                onAddNote = { onNewNote(state.selected.toString()) },
                onOpenNote = onOpenNote,
            )
        }
    }

    scheduleDialog?.let { dialog ->
        ScheduleDialog(
            item = dialog.item,
            // A new item added from the calendar repeats on the weekday of the selected date.
            defaultDays = DateUtils.weekdayBit(state.selected),
            onSave = { viewModel.saveSchedule(it); scheduleDialog = null },
            onDismiss = { scheduleDialog = null },
        )
    }
    reminderDialog?.let { dialog ->
        ReminderDialog(
            item = dialog.item,
            defaultDate = state.selected.toString(),
            onSave = { viewModel.saveReminder(it); reminderDialog = null },
            onDismiss = { reminderDialog = null },
        )
    }
}

@Composable
private fun MonthHeader(month: YearMonth, onPrevious: () -> Unit, onNext: () -> Unit, onToday: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
        }
        Text(
            text = month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
        }
        TextButton(onClick = onToday) { Text("Today") }
    }
}

/** The month as rows of seven cells. Each cell shows up to three dots: schedule, reminders and notes. */
@Composable
private fun MonthGrid(state: CalendarUiState, onSelect: (LocalDate) -> Unit) {
    val month = state.month
    val offset = month.atDay(1).dayOfWeek.value - 1 // Monday = 0, so this many empty cells come first
    val rows = (offset + month.lengthOfMonth() + 6) / 7
    val today = LocalDate.now()

    Column {
        Row {
            DateUtils.WEEKDAYS.forEach {
                Text(
                    text = it.take(1),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        repeat(rows) { row ->
            Row {
                repeat(7) { column ->
                    val day = row * 7 + column - offset + 1
                    if (day < 1 || day > month.lengthOfMonth()) {
                        Spacer(Modifier.weight(1f).height(48.dp))
                    } else {
                        val date = month.atDay(day)
                        DayCell(
                            day = day,
                            selected = date == state.selected,
                            isToday = date == today,
                            hasSchedule = state.hasSchedule(date),
                            hasReminder = state.hasReminder(date),
                            hasNote = state.hasNote(date),
                            onClick = { onSelect(date) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    selected: Boolean,
    isToday: Boolean,
    hasSchedule: Boolean,
    hasReminder: Boolean,
    hasNote: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier.height(48.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (selected) cs.primary else Color.Transparent)
                .then(if (isToday && !selected) Modifier.border(1.dp, cs.primary, CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$day",
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) cs.onPrimary else cs.onSurface,
            )
        }
        Row(Modifier.height(8.dp).padding(top = 3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (hasSchedule) Dot(cs.primary)
            if (hasReminder) Dot(cs.error)
            if (hasNote) Dot(cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(Modifier.size(5.dp).clip(CircleShape).background(color))
}

@Composable
private fun Legend() {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        listOf("Schedule" to cs.primary, "Reminders" to cs.error, "Notes" to cs.onSurfaceVariant).forEach { (label, color) ->
            Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(color))
                Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

/** Everything planned on the selected date, with buttons to add more. */
@Composable
private fun DayDetails(
    state: CalendarUiState,
    onToggleSchedule: (String, Boolean) -> Unit,
    onEditSchedule: (Schedule) -> Unit,
    onDeleteSchedule: (String) -> Unit,
    onToggleReminder: (Reminder, Boolean) -> Unit,
    onEditReminder: (Reminder) -> Unit,
    onDeleteReminder: (String) -> Unit,
    onAddSchedule: () -> Unit,
    onAddReminder: () -> Unit,
    onAddNote: () -> Unit,
    onOpenNote: (String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
            Text(
                DateUtils.fullDate(state.selected),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            Row(Modifier.padding(horizontal = 8.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AddChip("Schedule", onAddSchedule)
                AddChip("Reminder", onAddReminder)
                AddChip("Note", onAddNote)
            }

            if (state.schedule.isEmpty() && state.reminders.isEmpty() && state.notes.isEmpty()) {
                Text(
                    "Nothing planned for this day.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp),
                )
            }
            if (state.schedule.isNotEmpty()) {
                DetailLabel("Schedule · ${state.schedule.size}")
                state.schedule.forEach { row ->
                    TaskRow(
                        title = row.item.title,
                        subtitle = DateUtils.time12(row.item.time),
                        checked = row.done,
                        onToggle = { onToggleSchedule(row.item.id, !row.done) },
                        onEdit = { onEditSchedule(row.item) },
                        onDelete = { onDeleteSchedule(row.item.id) },
                    )
                }
            }
            if (state.reminders.isNotEmpty()) {
                DetailLabel("Reminders · ${state.reminders.size}")
                state.reminders.forEach { reminder ->
                    TaskRow(
                        title = reminder.title,
                        subtitle = DateUtils.time12(reminder.time),
                        checked = reminder.done,
                        onToggle = { onToggleReminder(reminder, !reminder.done) },
                        onEdit = { onEditReminder(reminder) },
                        onDelete = { onDeleteReminder(reminder.id) },
                    )
                }
            }
            if (state.notes.isNotEmpty()) {
                DetailLabel("Notes · ${state.notes.size}")
                state.notes.forEach { note ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpenNote(note.id) }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Create, contentDescription = null, modifier = Modifier.size(20.dp))
                        Text(
                            note.title.ifBlank { "Untitled" },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 8.dp, top = 12.dp, bottom = 2.dp),
    )
}

@Composable
private fun AddChip(label: String, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp)) },
    )
}
