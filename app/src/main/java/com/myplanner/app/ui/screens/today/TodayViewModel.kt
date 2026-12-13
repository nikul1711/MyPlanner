package com.myplanner.app.ui.screens.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myplanner.app.data.models.Reminder
import com.myplanner.app.data.models.Schedule
import com.myplanner.app.data.repository.NoteRepository
import com.myplanner.app.data.repository.ReminderRepository
import com.myplanner.app.data.repository.ScheduleRepository
import com.myplanner.app.data.repository.SettingsRepository
import com.myplanner.app.util.DateUtils
import com.myplanner.app.util.StreakCalculator
import com.myplanner.app.util.runsOn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** A schedule item plus whether it is ticked today. */
data class ScheduleItemUi(val item: Schedule, val done: Boolean)

/** Everything the Today screen needs to draw itself. The screen only reads this: it holds no logic. */
data class TodayUiState(
    val greeting: String = "",
    val name: String = "",
    val dateLabel: String = "",
    val schedule: List<ScheduleItemUi> = emptyList(),
    val reminders: List<Reminder> = emptyList(),
    val notesToday: Int = 0,
    val streak: Int = 0,
    val doneCount: Int = 0,
    val totalCount: Int = 0,
) {
    val percent: Int get() = if (totalCount == 0) 0 else doneCount * 100 / totalCount
    val remindersDone: Int get() = reminders.count { it.done }
}

class TodayViewModel(
    settingsRepository: SettingsRepository,
    private val scheduleRepository: ScheduleRepository,
    private val reminderRepository: ReminderRepository,
    noteRepository: NoteRepository,
) : ViewModel() {

    // combine() joins several database flows into one. Whenever any table changes, this block runs again.
    val uiState: StateFlow<TodayUiState> =
        combine(
            settingsRepository.settings,
            scheduleRepository.items,
            scheduleRepository.done,
            reminderRepository.reminders,
            noteRepository.notes,
        ) { settings, items, done, reminders, notes ->
            val today = DateUtils.today()
            val iso = today.toString()
            val doneToday = done.filter { it.date == iso }.map { it.itemId }.toSet()
            val schedule = items.filter { it.runsOn(today) }.map { ScheduleItemUi(it, it.id in doneToday) }
            val todaysReminders = reminders.filter { it.date == iso }
            TodayUiState(
                greeting = DateUtils.greeting(),
                name = settings?.name.orEmpty(),
                dateLabel = DateUtils.fullDate(today),
                schedule = schedule,
                reminders = todaysReminders,
                notesToday = notes.count { it.date == iso },
                streak = StreakCalculator.compute(done.map { it.date }.toSet(), today),
                doneCount = schedule.count { it.done } + todaysReminders.count { it.done },
                totalCount = schedule.size + todaysReminders.size,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState())

    fun setSchedule(itemId: String, done: Boolean) = viewModelScope.launch {
        scheduleRepository.setDone(DateUtils.today().toString(), itemId, done)
    }

    fun saveSchedule(item: Schedule) = viewModelScope.launch { scheduleRepository.save(item) }

    fun deleteSchedule(id: String) = viewModelScope.launch { scheduleRepository.delete(id) }

    fun setReminderDone(reminder: Reminder, done: Boolean) = viewModelScope.launch {
        reminderRepository.setDone(reminder, done)
    }

    fun saveReminder(reminder: Reminder) = viewModelScope.launch { reminderRepository.save(reminder) }

    fun deleteReminder(id: String) = viewModelScope.launch { reminderRepository.delete(id) }
}
