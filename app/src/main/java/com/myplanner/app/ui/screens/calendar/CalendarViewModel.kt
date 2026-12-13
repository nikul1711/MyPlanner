package com.myplanner.app.ui.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myplanner.app.data.models.Note
import com.myplanner.app.data.models.Reminder
import com.myplanner.app.data.models.Schedule
import com.myplanner.app.data.repository.NoteRepository
import com.myplanner.app.data.repository.ReminderRepository
import com.myplanner.app.data.repository.ScheduleRepository
import com.myplanner.app.ui.screens.today.ScheduleItemUi
import com.myplanner.app.util.DateUtils
import com.myplanner.app.util.runsOn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val month: YearMonth = YearMonth.now(),
    val selected: LocalDate = LocalDate.now(),
    /** Weekday bits that have at least one schedule item. Used to put a dot under each matching date. */
    val scheduleDays: Int = 0,
    val reminderDates: Set<String> = emptySet(),
    val noteDates: Set<String> = emptySet(),
    // What is planned on the selected date:
    val schedule: List<ScheduleItemUi> = emptyList(),
    val reminders: List<Reminder> = emptyList(),
    val notes: List<Note> = emptyList(),
) {
    fun hasSchedule(date: LocalDate) = (scheduleDays and DateUtils.weekdayBit(date)) != 0
    fun hasReminder(date: LocalDate) = date.toString() in reminderDates
    fun hasNote(date: LocalDate) = date.toString() in noteDates
}

class CalendarViewModel(
    private val scheduleRepository: ScheduleRepository,
    private val reminderRepository: ReminderRepository,
    noteRepository: NoteRepository,
) : ViewModel() {

    // These two are the screen's own state: which month is shown and which date is selected.
    private val month = MutableStateFlow(YearMonth.now())
    private val selected = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<CalendarUiState> =
        combine(
            month,
            selected,
            scheduleRepository.items,
            scheduleRepository.done,
            combine(reminderRepository.reminders, noteRepository.notes) { r, n -> r to n },
        ) { month, selected, items, done, (reminders, notes) ->
            val iso = selected.toString()
            val doneOnDay = done.filter { it.date == iso }.map { it.itemId }.toSet()
            CalendarUiState(
                month = month,
                selected = selected,
                scheduleDays = items.fold(0) { mask, item -> mask or item.days },
                reminderDates = reminders.map { it.date }.toSet(),
                noteDates = notes.map { it.date }.toSet(),
                schedule = items.filter { it.runsOn(selected) }.map { ScheduleItemUi(it, it.id in doneOnDay) },
                reminders = reminders.filter { it.date == iso },
                notes = notes.filter { it.date == iso },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    fun select(date: LocalDate) {
        selected.value = date
        month.value = YearMonth.from(date)
    }

    fun previousMonth() = month.update { it.minusMonths(1) }

    fun nextMonth() = month.update { it.plusMonths(1) }

    fun goToToday() = select(LocalDate.now())

    fun setSchedule(itemId: String, done: Boolean) = viewModelScope.launch {
        scheduleRepository.setDone(selected.value.toString(), itemId, done)
    }

    fun saveSchedule(item: Schedule) = viewModelScope.launch { scheduleRepository.save(item) }

    fun deleteSchedule(id: String) = viewModelScope.launch { scheduleRepository.delete(id) }

    fun setReminderDone(reminder: Reminder, done: Boolean) = viewModelScope.launch {
        reminderRepository.setDone(reminder, done)
    }

    fun saveReminder(reminder: Reminder) = viewModelScope.launch { reminderRepository.save(reminder) }

    fun deleteReminder(id: String) = viewModelScope.launch { reminderRepository.delete(id) }
}
