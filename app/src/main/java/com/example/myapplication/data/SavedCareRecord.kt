package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "care_records")
data class SavedCareRecord(
    @PrimaryKey(autoGenerate = true)
    val recordId: Int = 0,
    val careItemId: Int,
    val title: String,
    val category: String,
    val recordDate: String,
    val isCompleted: Boolean = false,
    val memo: String = "",
    @ColumnInfo(defaultValue = "'default_pet'")
    val petId: String = "default_pet"
)
