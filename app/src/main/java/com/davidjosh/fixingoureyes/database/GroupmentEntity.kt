package com.davidjosh.fixingoureyes.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "groupments")
data class GroupmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val groupName: String,
    val startTime: String,
    val endTime: String,
    val selectedApps: String,
    val theme: String = "Default"
)
