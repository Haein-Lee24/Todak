package com.example.myapplication.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.R

class HomeViewModel : ViewModel() {
    var selectedCategory by mutableStateOf(R.string.category_all)
        private set
    private val careItems = listOf(
        CareItem(
            titleRes = R.string.sample_care_walk,
            categoryRes = R.string.category_exercise,
            descriptionRes = R.string.sample_walk_description,
            frequencyRes = R.string.sample_walk_frequency
        ),
        CareItem(
            titleRes = R.string.sample_care_brush_teeth,
            categoryRes = R.string.category_hygiene,
            descriptionRes = R.string.sample_brush_description,
            frequencyRes = R.string.sample_brush_frequency
        )
    )

    fun findCareItem(titleRes: Int): CareItem? =
        careItems.firstOrNull { it.titleRes == titleRes }

    val visibleCareItems: List<CareItem>
        get() = if (selectedCategory == R.string.category_all) {
            careItems
        } else {
            careItems.filter { item -> item.categoryRes == selectedCategory }
        }
    fun selectCategory(category: Int) {
        selectedCategory = category
    }
}

data class CareItem(
    val titleRes: Int,
    val categoryRes: Int,
    val descriptionRes: Int,
    val frequencyRes: Int
)