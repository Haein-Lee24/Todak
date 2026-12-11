package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.R
import androidx.compose.material3.TextButton
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.myapplication.network.CareItemResponse
import androidx.compose.material3.CircularProgressIndicator
@Composable
fun HomeScreen(
    recentCondition: String,
    onStartRecord: () -> Unit,
    memo: String,
    isMemoConfirmed: Boolean,
    onConfirmMemo: () -> Unit,
    onViewRecords: () -> Unit,
    modifier: Modifier = Modifier ,
    selectedCategory: Int,
    onCategorySelect: (Int) -> Unit,
    visibleCareItems: List<CareItemResponse> = emptyList(),
    onCareItemClick: (CareItemResponse) -> Unit,
    careLoadState: CareLoadState = CareLoadState.Success,
    onRetryCareItems: () -> Unit = {},
    onRegisterPet: () -> Unit = {},
    petName: String = stringResource(R.string.pet_name),
    profileInfo: String = stringResource(R.string.pet_info),
    healthMemo: String = stringResource(R.string.pet_health_memo),
    photoUri: String? = null,
    petSelector: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.profile_gap)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineSmall
            )

            TextButton(onClick = onViewRecords) {
                Text(text = stringResource(R.string.view_all_records))
            }
        }

        petSelector()

        PetProfileCard(
            petName = petName,
            profileInfo = profileInfo,
            healthMemo = healthMemo,
            photoUri = photoUri

        )

        TextButton(onClick = onRegisterPet) {
            Text(text = stringResource(R.string.pet_add_action))
        }

        ConditionSummaryCard(summary = recentCondition)

        Button(onClick = onStartRecord) {
            Text(text = stringResource(R.string.start_daily_record))
        }

        FamilyMemoCard(
            memo = memo,
            isConfirmed = isMemoConfirmed,
            onConfirmMemo = onConfirmMemo
        )
        Text(
            text = stringResource(R.string.today_care_title),
            style = MaterialTheme.typography.titleLarge
        )

        CareCategoryFilter(
            selectedCategory = selectedCategory,
            onCategorySelect = onCategorySelect
        )

        when (careLoadState) {
            CareLoadState.Loading -> {
                CircularProgressIndicator()
            }

            CareLoadState.Error -> {
                Text(text = stringResource(R.string.care_load_error))
                Button(onClick = onRetryCareItems) {
                    Text(text = stringResource(R.string.care_retry))
                }
            }

            CareLoadState.Success -> {
                if (visibleCareItems.isEmpty()) {
                    Text(text = stringResource(R.string.care_empty))
                }

                visibleCareItems.forEach { item ->
                    Card(
                        onClick = { onCareItemClick(item) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.title,
                            modifier = Modifier.padding(
                                dimensionResource(R.dimen.profile_padding)
                            ),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConditionSummaryCard(
    summary: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Text(text = summary)
    }
}

@Composable
private fun FamilyMemoCard(
    memo: String,
    isConfirmed: Boolean,
    onConfirmMemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column {
            Text(
                text = stringResource(R.string.family_memo_title),
                style = MaterialTheme.typography.titleMedium
            )

            if (memo.isBlank()) {
                Text(text = stringResource(R.string.family_memo_empty))
            } else {
                Text(text = memo)

                if (isConfirmed) {
                    Text(text = stringResource(R.string.memo_confirmed))
                } else {
                    Button(onClick = onConfirmMemo) {
                        Text(text = stringResource(R.string.confirm_memo))
                    }
                }
            }
        }
    }
}


@Composable
private fun PetProfileCard(
    petName: String,
    profileInfo: String,
    healthMemo: String,
    modifier: Modifier = Modifier,
    photoUri: String? = null,
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant,
            contentColor = colors.onSurfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.profile_padding)),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.profile_gap)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.profile_avatar_size))
                    .background(colors.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = petName.take(1),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onPrimaryContainer
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = petName,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface
                )
                Text(
                    text = profileInfo,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (healthMemo.isNotBlank()) {
                    Text(
                        text = healthMemo,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun CareCategoryFilter(
    selectedCategory: Int,
    onCategorySelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf(
        R.string.category_all,
        R.string.category_health,
        R.string.category_hygiene,
        R.string.category_exercise,
        R.string.category_meal
    )

    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.category_gap)
        )
    ) {
        items(categories) { category ->
            FilterChip(
                selected = category == selectedCategory,
                onClick = { onCategorySelect(category) },
                label = { Text(text = stringResource(category)) }
            )
        }
    }
}

@Preview(showBackground = true, locale = "ko")
@Composable
private fun HomeScreenPreview() {
    var selectedCategory by remember { mutableStateOf(R.string.category_all) }
    MaterialTheme {
        HomeScreen(
            recentCondition = stringResource(R.string.preview_recent_condition),
            onStartRecord = {},
            memo = stringResource(R.string.preview_family_memo),
            isMemoConfirmed = false,
            onConfirmMemo = {},
            onViewRecords = {},
            selectedCategory = selectedCategory,
            onCategorySelect = { selectedCategory = it },
            visibleCareItems = listOf(
                CareItemResponse(
                    id = 1,
                    title = stringResource(R.string.sample_care_walk),
                    category = "exercise",
                    description = stringResource(R.string.sample_walk_description),
                    frequency = stringResource(R.string.sample_walk_frequency)
                )
            ),
            onCareItemClick = {},
        )
    }
}

@Preview(showBackground = true, locale = "ko")
@Composable
private fun CareCategoryFilterPreview() {
    MaterialTheme {
        CareCategoryFilter(
            selectedCategory = R.string.category_health,
            onCategorySelect = {}
        )
    }
}