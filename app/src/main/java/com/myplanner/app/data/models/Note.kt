package com.myplanner.app.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey val id: String,
    val notebookId: String?,
    val title: String,
    val body: String,
    val date: String,
    val updatedAt: Long,
)