package com.myplanner.app.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class Settings(@PrimaryKey val id: Int = 0,
                    val name: String = "Friend",
                    /** "purple", "green", "indigo" or "dynamic". */
                    val colorTheme: String = "purple",
                    /** "system", "light" or "dark". */
                    val mode: String = "system",)
