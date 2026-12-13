package com.myplanner.app.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notebooks")
data class Notebook(  @PrimaryKey val id: String,
                      val name: String,
                      val createdAt: Long,)
