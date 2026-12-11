package com.example.final_2415860.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.final_2415860.data.CareDatabase
import com.example.final_2415860.data.NetworkCareRepository
import com.example.final_2415860.network.CareApi
import com.example.final_2415860.ui.screens.HomeViewModel

object AppViewModelProvider {
    private val careItemsUrl =
        "https://raw.githubusercontent.com/Haein-Lee24/Todak/refs/heads/master/care_items.json"

    val Factory = viewModelFactory {
        initializer {
            val application = checkNotNull(this[APPLICATION_KEY])
            val database = CareDatabase.getDatabase(application)

            HomeViewModel(
                repository = NetworkCareRepository(
                    apiService = CareApi.service,
                    careItemsUrl = careItemsUrl,
                    dao = database.savedCareRecordDao()
                ),
                savedStateHandle = createSavedStateHandle()
            )
        }
    }
}
