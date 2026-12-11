package com.example.myapplication.ui

import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.data.NetworkCareRepository
import com.example.myapplication.network.CareApi
import com.example.myapplication.ui.screens.HomeViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.example.myapplication.data.CareDatabase

object AppViewModelProvider {
    private val careItemsUrl = "https://raw.githubusercontent.com/Haein-Lee24/Todak/refs/heads/master/care_items.json"

    val Factory = viewModelFactory {
        initializer {
            val application = checkNotNull(this[APPLICATION_KEY])
            val database = CareDatabase.getDatabase(application)

            HomeViewModel(
                repository = NetworkCareRepository(
                    apiService = CareApi.service,
                    careItemsUrl = careItemsUrl,
                    dao = database.savedCareRecordDao()
                )
            )
        }
    }
}

