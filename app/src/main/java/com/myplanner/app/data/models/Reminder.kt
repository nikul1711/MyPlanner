package com.myplanner.app.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val time: String,
    val done: Boolean,
)
