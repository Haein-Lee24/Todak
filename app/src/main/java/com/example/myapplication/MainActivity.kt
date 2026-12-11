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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme(dynamicColor = false) {
                val homeViewModel: HomeViewModel = viewModel()
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                recentCondition = stringResource(R.string.no_condition_records),
                                onStartRecord = {},
                                memo = "",
                                isMemoConfirmed = false,
                                onConfirmMemo = {},
                                onViewRecords = {},
                                selectedCategory = homeViewModel.selectedCategory,
                                onCategorySelect = homeViewModel::selectCategory,
                                visibleCareItems = homeViewModel.visibleCareItems,
                                onCareItemClick = { item ->
                                    navController.navigate("care_detail/${item.titleRes}")
                                }
                            )
                        }

                        composable(
                            route = "care_detail/{titleRes}",
                            arguments = listOf(
                                navArgument("titleRes") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val titleRes = requireNotNull(entry.arguments).getInt("titleRes")
                            val item = homeViewModel.findCareItem(titleRes)

                            if (item != null) {
                                CareDetailScreen(
                                    item = item,
                                    onBackClick = { navController.navigateUp() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AppTheme(dynamicColor =  false) {
        Greeting("Android")
    }
}