package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import com.example.myapplication.R
import com.example.myapplication.network.CareItemResponse
import com.example.myapplication.ui.theme.AppTheme

@Composable
fun HomeScreen(
    recentCondition: String,
    onStartRecord: () -> Unit,
    memo: String,
    onSaveMemo: (String, () -> Unit) -> Unit,
    memoSaving: Boolean,
    memoSaveFailed: Boolean,
    completedCareCount: Int,
    totalCareCount: Int,
    onViewRecords: () -> Unit,
    selectedCategory: Int,
    onCategorySelect: (Int) -> Unit,
    onCareItemClick: (CareItemResponse) -> Unit,
    modifier: Modifier = Modifier,
    visibleCareItems: List<CareItemResponse> = emptyList(),
    careLoadState: CareLoadState = CareLoadState.Success,
    onRetryCareItems: () -> Unit = {},
    petName: String = stringResource(R.string.pet_name),
    profileInfo: String = stringResource(R.string.pet_info),
    healthMemo: String = stringResource(R.string.pet_health_memo),
    photoUri: String? = null
) {
    val colors = MaterialTheme.colorScheme
    val gap = dimensionResource(R.dimen.profile_gap)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = dimensionResource(R.dimen.screen_padding),
            vertical = gap
        ),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primary
                )

                TextButton(onClick = onViewRecords) {
                    Text(stringResource(R.string.view_records))
                }
            }
        }

        item {
            PetProfileCard(
                petName = petName,
                profileInfo = profileInfo,
                healthMemo = healthMemo,
                photoUri = photoUri,
                completedCareCount = completedCareCount,
                totalCareCount = totalCareCount
            )
        }

        item {
            ConditionSummaryCard(
                recentCondition = recentCondition,
                onStartRecord = onStartRecord
            )
        }

        item {
            PersonalMemoCard(
                memo = memo,
                saving = memoSaving,
                saveFailed = memoSaveFailed,
                onSave = onSaveMemo
            )
        }

        item {
            Column {
                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.home_section_gap)
                    )
                )

                Text(
                    text = stringResource(R.string.home_care_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )

                Text(
                    text = stringResource(R.string.home_care_heading),
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }

        item {
            CareCategoryFilter(
                selectedCategory = selectedCategory,
                onCategorySelect = onCategorySelect
            )
        }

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
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        Text(stringResource(R.string.care_load_error))

                        OutlinedButton(
                            onClick = onRetryCareItems,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(stringResource(R.string.care_retry))
                        }
                    }
                }
            }

            CareLoadState.Success -> {
                if (visibleCareItems.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.care_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }

                items(
                    items = visibleCareItems,
                    key = { careItem -> careItem.id }
                ) { careItem ->
                    CareGuideCard(
                        careItem = careItem,
                        onClick = { onCareItemClick(careItem) }
                    )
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
    photoUri: String?,
    completedCareCount: Int,
    totalCareCount: Int
) {
    val colors = MaterialTheme.colorScheme
    val gap = dimensionResource(R.dimen.profile_gap)
    val smallGap = dimensionResource(R.dimen.category_gap)

    val progress = if (totalCareCount > 0) {
        completedCareCount.toFloat() / totalCareCount
    } else {
        0f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.profile_padding)),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.profile_avatar_size))
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = petName.take(1),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onPrimaryContainer
                    )

                    if (!photoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = null,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(smallGap)
                ) {
                    Text(
                        text = petName,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = profileInfo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            if (healthMemo.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = colors.surface
                ) {
                    Text(
                        text = healthMemo,
                        modifier = Modifier.padding(
                            horizontal = gap,
                            vertical = smallGap
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(smallGap)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.home_progress_title),
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(
                        text = stringResource(
                            R.string.home_progress_count,
                            completedCareCount,
                            totalCareCount
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ConditionSummaryCard(
    recentCondition: String,
    onStartRecord: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.profile_padding)),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.profile_gap)
            )
        ) {
            Text(
                text = stringResource(R.string.home_condition_title),
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = if (recentCondition.isBlank()) {
                    stringResource(R.string.no_condition_records)
                } else {
                    recentCondition
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Button(
                onClick = onStartRecord,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.home_button_height)),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(stringResource(R.string.home_record_today))
            }
        }
    }
}

@Composable
private fun PersonalMemoCard(
    memo: String,
    saving: Boolean,
    saveFailed: Boolean,
    onSave: (String, () -> Unit) -> Unit
) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    var attemptedSave by rememberSaveable { mutableStateOf(false) }

    val colors = MaterialTheme.colorScheme
    val gap = dimensionResource(R.dimen.category_gap)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.profile_padding)),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.personal_memo_title),
                    style = MaterialTheme.typography.titleMedium
                )

                if (!editing) {
                    TextButton(
                        onClick = {
                            draft = memo
                            attemptedSave = false
                            editing = true
                        }
                    ) {
                        Text(stringResource(R.string.personal_memo_edit))
                    }
                }
            }

            if (editing) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !saving,
                    minLines = 2,
                    label = { Text(stringResource(R.string.personal_memo_title)) },
                    shape = MaterialTheme.shapes.small
                )

                if (attemptedSave && saveFailed) {
                    Text(
                        text = stringResource(R.string.personal_memo_error),
                        color = colors.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { editing = false },
                        enabled = !saving
                    ) {
                        Text(stringResource(R.string.personal_memo_cancel))
                    }

                    Button(
                        onClick = {
                            attemptedSave = true
                            onSave(draft) { editing = false }
                        },
                        enabled = !saving,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(stringResource(R.string.personal_memo_save))
                    }
                }
            } else {
                Text(
                    text = if (memo.isBlank()) {
                        stringResource(R.string.personal_memo_empty)
                    } else {
                        memo
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CareCategoryFilter(
    selectedCategory: Int,
    onCategorySelect: (Int) -> Unit
) {
    val categories = listOf(
        R.string.category_all,
        R.string.category_health,
        R.string.category_hygiene,
        R.string.category_exercise,
        R.string.category_meal
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.category_gap)
        )
    ) {
        items(categories) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelect(category) },
                label = { Text(stringResource(category)) },
                shape = MaterialTheme.shapes.small
            )
        }
    }
}

@Composable
private fun CareGuideCard(
    careItem: CareItemResponse,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val categoryLabel = when (careItem.category) {
        "health" -> stringResource(R.string.category_health)
        "hygiene" -> stringResource(R.string.category_hygiene)
        "exercise" -> stringResource(R.string.category_exercise)
        "meal" -> stringResource(R.string.category_meal)
        else -> careItem.category
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.profile_padding)),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.profile_gap)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.care_thumb_size))
                    .background(
                        color = colors.secondaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = categoryLabel.take(1),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSecondaryContainer
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.category_gap)
                )
            ) {
                Text(
                    text = categoryLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )

                Text(
                    text = careItem.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = careItem.frequency,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

/*

@Preview(showBackground = true, locale = "ko")
@Composable
private fun HomeScreenPreview() {
    AppTheme(dynamicColor = false) {
        HomeScreen(
            recentCondition = stringResource(R.string.preview_recent_condition),
            onStartRecord = {},
            memo = "",
            onSaveMemo = { _, onSuccess -> onSuccess() },
            memoSaving = false,
            memoSaveFailed = false,
            completedCareCount = 2,
            totalCareCount = 4,
            onViewRecords = {},
            selectedCategory = R.string.category_all,
            onCategorySelect = {},
            onCareItemClick = {},
            visibleCareItems = listOf(
                CareItemResponse(
                    id = 1,
                    title = stringResource(R.string.sample_care_walk),
                    category = "exercise",
                    description = stringResource(R.string.sample_walk_description),
                    frequency = stringResource(R.string.sample_walk_frequency)
                )
            )
        )
    }
}
*/
