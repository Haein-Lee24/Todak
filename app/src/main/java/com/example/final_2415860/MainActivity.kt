package com.example.final_2415860

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.final_2415860.data.SavedCareRecord
import com.example.final_2415860.ui.AppViewModelProvider
import com.example.final_2415860.ui.screens.AddCareScreen
import com.example.final_2415860.ui.screens.CareRecordsScreen
import com.example.final_2415860.ui.screens.ConditionScreen
import com.example.final_2415860.ui.screens.EditCareRecordScreen
import com.example.final_2415860.ui.screens.HomeScreen
import com.example.final_2415860.ui.screens.HomeViewModel
import com.example.final_2415860.ui.theme.AppTheme
import com.example.final_2415860.R


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AppTheme(dynamicColor = false) {
                val homeViewModel: HomeViewModel =
                    viewModel(factory = AppViewModelProvider.Factory)
                val navController = rememberNavController()

                val openRecord: (Int) -> Unit = { recordId ->
                    homeViewModel.beginEdit()
                    navController.navigate("edit_record/$recordId")
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            val latestCondition =
                                homeViewModel.latestCondition.collectAsState().value

                            val today = homeViewModel.todayDate()
                            val todayFlow = remember(homeViewModel, today) {
                                homeViewModel.getDailyCareItems(today)
                            }
                            val todayRecords =
                                todayFlow.collectAsState(initial = emptyList()).value

                            val personalMemo =
                                homeViewModel.personalMemo.collectAsState(initial = null).value

                            HomeScreen(
                                petName = stringResource(R.string.pet_name),
                                profileInfo = stringResource(R.string.pet_info),
                                healthMemo = stringResource(R.string.pet_health_memo),
                                photoUri = stringResource(R.string.default_pet_photo_url),

                                recentCondition = latestCondition?.memo.orEmpty(),
                                onStartRecord = {
                                    homeViewModel.beginCondition()
                                    navController.navigate("condition_entry")
                                },

                                memo = personalMemo?.memo.orEmpty(),
                                onSaveMemo = homeViewModel::savePersonalMemo,
                                memoSaving = homeViewModel.editBusy,
                                memoSaveFailed = homeViewModel.editFailed,

                                todayRecords = todayRecords,
                                onViewRecords = {
                                    homeViewModel.selectToday()
                                    navController.navigate("care_records")
                                },
                                onAddCare = {
                                    homeViewModel.beginAddCare()
                                    navController.navigate("add_care")
                                },
                                onOpenCare = openRecord,
                                onToggleCompleted = homeViewModel::toggleCompleted
                            )
                        }

                        composable("add_care") { entry ->
                            AddCareScreen(
                                title = homeViewModel.addTitle,
                                onTitleChange = homeViewModel::changeAddTitle,
                                category = homeViewModel.addCategory,
                                onCategoryChange = homeViewModel::changeAddCategory,
                                memo = homeViewModel.addMemo,
                                onMemoChange = homeViewModel::changeAddMemo,
                                showRecommendations = homeViewModel.showRecommendations,
                                onShowRecommendationsChange =
                                    homeViewModel::changeShowRecommendations,
                                saving = homeViewModel.editBusy,
                                failed = homeViewModel.editFailed,
                                recommendedItems = homeViewModel.recommendedCareItems,
                                careLoadState = homeViewModel.careLoadState,
                                onRetryRecommendations = homeViewModel::retryCareItems,
                                onSave = {
                                    homeViewModel.addCustomCare {
                                        if (navController.currentBackStackEntry == entry) {
                                            navController.popBackStack()
                                        }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("condition_entry") { entry ->
                            val title = stringResource(R.string.condition_record_title)

                            ConditionScreen(
                                petName = stringResource(R.string.pet_name),
                                appetite = homeViewModel.conditionAppetite,
                                onAppetiteChange = homeViewModel::changeConditionAppetite,
                                energy = homeViewModel.conditionEnergy,
                                onEnergyChange = homeViewModel::changeConditionEnergy,
                                note = homeViewModel.conditionNote,
                                onNoteChange = homeViewModel::changeConditionNote,
                                isSaving = homeViewModel.editBusy,
                                saveFailed = homeViewModel.editFailed,
                                onSave = { memo ->
                                    homeViewModel.saveCondition(title, memo) {
                                        if (navController.currentBackStackEntry == entry) {
                                            navController.popBackStack()
                                        }
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("care_records") {
                            val uiState =
                                homeViewModel.recordsUiState.collectAsState().value

                            CareRecordsScreen(
                                uiState = uiState,
                                onPreviousDay = { homeViewModel.moveRecordDate(-1) },
                                onNextDay = { homeViewModel.moveRecordDate(1) },
                                onBackClick = { navController.navigateUp() },
                                onRecordClick = openRecord
                            )
                        }

                        composable(
                            route = "edit_record/{recordId}",
                            arguments = listOf(
                                navArgument("recordId") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val recordId = requireNotNull(entry.arguments)
                                .getInt("recordId")

                            val recordFlow = remember(recordId, homeViewModel) {
                                homeViewModel.getRecordById(recordId)
                            }

                            val result = produceState<RecordLookup>(
                                initialValue = RecordLookup.Loading,
                                key1 = recordFlow
                            ) {
                                recordFlow.collect { record ->
                                    value = if (record == null) {
                                        RecordLookup.Missing
                                    } else {
                                        RecordLookup.Found(record)
                                    }
                                }
                            }

                            val returnToPrevious: () -> Unit = {
                                if (navController.currentBackStackEntry == entry) {
                                    navController.navigateUp()
                                }
                            }

                            when (val lookup = result.value) {
                                RecordLookup.Loading -> {
                                    CircularProgressIndicator()
                                }

                                RecordLookup.Missing -> {
                                    Column {
                                        Text(stringResource(R.string.record_unavailable))
                                        TextButton(onClick = returnToPrevious) {
                                            Text(stringResource(R.string.symbol_back))
                                        }
                                    }
                                }

                                is RecordLookup.Found -> {
                                    val record = homeViewModel.editDraft
                                        ?.takeIf { it.recordId == recordId }
                                        ?: lookup.record

                                    EditCareRecordScreen(
                                        record = record,
                                        busy = homeViewModel.editBusy,
                                        failed = homeViewModel.editFailed,
                                        onCompletedChange = { completed ->
                                            homeViewModel.changeCompleted(record, completed)
                                        },
                                        onMemoChange = { memo ->
                                            homeViewModel.changeMemo(record, memo)
                                        },
                                        onSaveClick = {
                                            homeViewModel.saveEditedRecord(
                                                record,
                                                returnToPrevious
                                            )
                                        },
                                        onDeleteClick = {
                                            homeViewModel.deleteEditedRecord(
                                                record,
                                                returnToPrevious
                                            )
                                        },
                                        onBackClick = returnToPrevious
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private sealed interface RecordLookup {
    object Loading : RecordLookup
    object Missing : RecordLookup
    data class Found(val record: SavedCareRecord) : RecordLookup
}