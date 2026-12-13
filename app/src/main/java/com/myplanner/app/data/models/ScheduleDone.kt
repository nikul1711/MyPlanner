package com.myplanner.app.data.models

import androidx.room.Entity

@Entity(tableName = "schedule_done", primaryKeys = ["date", "itemId"])
data class ScheduleDone(
    val date: String,
    val itemId: String
)
