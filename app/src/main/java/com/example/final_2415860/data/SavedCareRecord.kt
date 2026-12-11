package com.example.final_2415860.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "care_records")
data class SavedCareRecord(
    @PrimaryKey(autoGenerate = true)
    val recordId: Int = 0,
    val careItemId: Int,
    val title: String,
    val category: String,
    val recordDate: String,
    val isCompleted: Boolean = false,
    val memo: String = ""
)
