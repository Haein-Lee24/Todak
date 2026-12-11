package com.example.final_2415860.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.final_2415860.R
import com.example.final_2415860.network.CareItemResponse

@Composable
fun AddCareScreen(
    title: String,
    onTitleChange: (String) -> Unit,
    category: String,
    onCategoryChange: (String) -> Unit,
    memo: String,
    onMemoChange: (String) -> Unit,
    showRecommendations: Boolean,
    onShowRecommendationsChange: (Boolean) -> Unit,
    saving: Boolean,
    failed: Boolean,
    recommendedItems: List<CareItemResponse>,
    careLoadState: CareLoadState,
    onRetryRecommendations: () -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf(
        "health" to R.string.category_health,
        "hygiene" to R.string.category_hygiene,
        "exercise" to R.string.category_exercise,
        "meal" to R.string.category_meal
    )

    val gap = dimensionResource(R.dimen.profile_gap)
    val smallGap = dimensionResource(R.dimen.category_gap)
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = dimensionResource(R.dimen.screen_padding))
    ) {
        TextButton(onClick = onBack, enabled = !saving) {
            Text(stringResource(R.string.back_to_home))
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = gap),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            item {
                Text(
                    text = stringResource(R.string.custom_care_add),
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.custom_care_name)) },
                    singleLine = true,
                    enabled = !saving,
                    shape = MaterialTheme.shapes.small
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(smallGap)) {
                    Text(
                        text = stringResource(R.string.custom_care_category),
                        style = MaterialTheme.typography.titleSmall
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(smallGap)) {
                        items(categories) { (value, labelRes) ->
                            FilterChip(
                                selected = category == value,
                                onClick = { onCategoryChange(value) },
                                enabled = !saving,
                                label = { Text(stringResource(labelRes)) },
                                shape = MaterialTheme.shapes.small
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = memo,
                    onValueChange = onMemoChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.record_memo_label)) },
                    minLines = 3,
                    enabled = !saving,
                    shape = MaterialTheme.shapes.small
                )
            }

            item {
                OutlinedButton(
                    onClick = { onShowRecommendationsChange(!showRecommendations) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !saving,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        stringResource(
                            if (showRecommendations) {
                                R.string.care_recommendations_close
                            } else {
                                R.string.care_recommendations_open
                            }
                        )
                    )
                }
            }

            if (showRecommendations) {
                when (careLoadState) {
                    CareLoadState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    CareLoadState.Error -> {
                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(smallGap)
                            ) {
                                Text(
                                    text = stringResource(R.string.care_load_error),
                                    color = colors.error
                                )

                                TextButton(onClick = onRetryRecommendations) {
                                    Text(stringResource(R.string.care_retry))
                                }
                            }
                        }
                    }

                    CareLoadState.Success -> {
                        if (recommendedItems.isEmpty()) {
                            item {
                                Text(stringResource(R.string.care_recommendations_empty))
                            }
                        }

                        items(
                            items = recommendedItems,
                            key = { item -> item.id }
                        ) { item ->
                            val categoryRes = categories
                                .firstOrNull { it.first == item.category }
                                ?.second

                            Card(
                                onClick = {
                                    onTitleChange(item.title)

                                    // 앱에 등록되지 않은 카테고리는 사용자가 직접 선택한다.
                                    onCategoryChange(
                                        if (categoryRes != null) item.category else ""
                                    )

                                    onShowRecommendationsChange(false)
                                },
                                enabled = !saving,
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(
                                    containerColor = colors.surfaceContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        dimensionResource(R.dimen.profile_padding)
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(smallGap)
                                ) {
                                    if (categoryRes != null) {
                                        Text(
                                            text = stringResource(categoryRes),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primary
                                        )
                                    }

                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    if (item.description.isNotBlank()) {
                                        Text(
                                            text = item.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurfaceVariant
                                        )
                                    }

                                    if (item.frequency.isNotBlank()) {
                                        Text(
                                            text = item.frequency,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (failed) {
            Text(
                text = stringResource(R.string.record_write_error),
                color = colors.error
            )
        }

        Button(
            onClick = onSave,
            enabled = !saving && title.isNotBlank() && category.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = gap)
                .height(dimensionResource(R.dimen.home_button_height)),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(stringResource(R.string.add_to_today_checklist))
        }
    }
}