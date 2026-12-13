package com.myplanner.app.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "schedule_items")
data class Schedule(@PrimaryKey val id: String,
                    val time: String,
                    val title: String,
                    val note: String,
                    val days: Int,)
