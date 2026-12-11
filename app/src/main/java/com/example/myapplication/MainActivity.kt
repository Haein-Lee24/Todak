package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.myapplication.ui.screens.HomeScreen
import com.example.myapplication.ui.theme.AppTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.Text
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.screens.HomeViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.ui.screens.CareDetailScreen
import com.example.myapplication.ui.AppViewModelProvider
import androidx.compose.runtime.collectAsState
import com.example.myapplication.ui.screens.CareRecordsScreen
import androidx.compose.runtime.remember
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import com.example.myapplication.ui.screens.EditCareRecordScreen
import androidx.compose.runtime.produceState
import com.example.myapplication.data.SavedCareRecord
import androidx.compose.foundation.layout.Column
import com.example.myapplication.ui.screens.ConditionScreen
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme(dynamicColor = false) {
                val homeViewModel: HomeViewModel =
                    viewModel(factory = AppViewModelProvider.Factory)
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            val latestCondition = homeViewModel.latestCondition.collectAsState().value
                            val today = homeViewModel.todayDate()
                            val todayFlow = remember(homeViewModel, today) {
                                homeViewModel.getDailyCareItems(today)
                            }
                            val todayRecords = todayFlow.collectAsState(initial = emptyList()).value
                            val personalMemo = homeViewModel.personalMemo.collectAsState(initial = null).value

                            HomeScreen(
                                petName = stringResource(R.string.pet_name),
                                profileInfo = stringResource(R.string.pet_info),
                                healthMemo = stringResource(R.string.pet_health_memo),
                                photoUri = stringResource(R.string.default_pet_photo_url),
                                recentCondition = latestCondition?.memo?.takeIf { it.isNotBlank() }
                                    ?: stringResource(R.string.no_condition_records),
                                onStartRecord = {
                                    homeViewModel.beginEdit()
                                    navController.navigate("condition_entry")
                                },
                                memo = personalMemo?.memo.orEmpty(),
                                onSaveMemo = homeViewModel::savePersonalMemo,
                                memoSaving = homeViewModel.editBusy,
                                memoSaveFailed = homeViewModel.editFailed,
                                completedCareCount = todayRecords.count { it.isCompleted },
                                totalCareCount = todayRecords.size,
                                onViewRecords = {
                                    homeViewModel.selectToday()
                                    navController.navigate("care_records")
                                },
                                selectedCategory = homeViewModel.selectedCategory,
                                onCategorySelect = homeViewModel::selectCategory,
                                visibleCareItems = homeViewModel.visibleCareItems,
                                onCareItemClick = { item ->
                                    homeViewModel.clearSaveResult()
                                    navController.navigate("care_detail/${item.id}")
                                },
                                careLoadState = homeViewModel.careLoadState,
                                onRetryCareItems = homeViewModel::retryCareItems,
                            )
                        }

                        composable("condition_entry") {
                            val title = stringResource(R.string.condition_record_title)

                            ConditionScreen(
                                petName = stringResource(R.string.pet_name),
                                isSaving = homeViewModel.editBusy,
                                saveFailed = homeViewModel.editFailed,
                                onSave = { memo ->
                                    homeViewModel.saveCondition(title, memo) {
                                        navController.popBackStack()
                                    }
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("care_records") {
                            val uiState = homeViewModel.recordsUiState.collectAsState()

                            CareRecordsScreen(
                                uiState = uiState.value,
                                onPreviousDay = { homeViewModel.moveRecordDate(-1) },
                                onNextDay = { homeViewModel.moveRecordDate(1) },
                                onBackClick = { navController.navigateUp() },
                                onRecordClick = { recordId ->
                                    homeViewModel.beginEdit()
                                    navController.navigate("edit_record/$recordId")
                                }
                            )
                        }
                        composable(
                            route = "edit_record/{recordId}",
                            arguments = listOf(
                                navArgument("recordId") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val recordId = requireNotNull(entry.arguments).getInt("recordId")
                            val recordFlow = remember(recordId, homeViewModel) {
                                homeViewModel.getRecordById(recordId)
                            }
                            val result = produceState<RecordLookup>(
                                initialValue = RecordLookup.Loading,
                                key1 = recordFlow
                            ) {
                                recordFlow.collect { record ->
                                    value = if (record == null) RecordLookup.Missing
                                    else RecordLookup.Found(record)
                                }
                            }

                            when (val lookup = result.value) {
                                RecordLookup.Loading -> {
                                    CircularProgressIndicator()
                                }

                                RecordLookup.Missing -> {
                                    Column {
                                        Text(text = stringResource(R.string.record_unavailable))
                                        TextButton(onClick = { navController.navigateUp() }) {
                                            Text(text = stringResource(R.string.back_to_records))
                                        }
                                    }
                                }

                                is RecordLookup.Found -> {
                                    val record = homeViewModel.editDraft
                                        ?.takeIf { it.recordId == lookup.record.recordId }
                                        ?: lookup.record

                                    val returnToList: () -> Unit = {
                                        if (navController.currentBackStackEntry == entry) {
                                            navController.navigateUp()
                                        }
                                    }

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
                                            homeViewModel.saveEditedRecord(record, returnToList)
                                        },
                                        onDeleteClick = {
                                            homeViewModel.deleteEditedRecord(record, returnToList)
                                        },
                                        onBackClick = returnToList
                                    )
                                }
                            }
                        }

                        composable(
                            route = "care_detail/{id}",
                            arguments = listOf(
                                navArgument("id") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val id = requireNotNull(entry.arguments).getInt("id")
                            val item = homeViewModel.findCareItem(id)

                            if (item != null) {
                                CareDetailScreen(
                                    item = item,
                                    onBackClick = { navController.navigateUp() },
                                    isSaving = homeViewModel.isSaving,
                                    isSaved = homeViewModel.savedRecordId != null,
                                    saveFailed = homeViewModel.saveFailed,
                                    onAddClick = { homeViewModel.addToTodayChecklist(item) }
                                )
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


