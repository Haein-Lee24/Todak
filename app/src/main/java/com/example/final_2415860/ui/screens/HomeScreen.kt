package com.example.final_2415860.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import coil.compose.AsyncImage
import com.example.final_2415860.data.SavedCareRecord
import com.example.final_2415860.ui.theme.AppTheme
import com.example.final_2415860.R
import androidx.compose.foundation.clickable


@Composable
fun HomeScreen(
    recentCondition: String,
    onStartRecord: () -> Unit,
    memo: String,
    onSaveMemo: (String, () -> Unit) -> Unit,
    memoSaving: Boolean,
    memoSaveFailed: Boolean,
    todayRecords: List<SavedCareRecord>,
    onViewRecords: () -> Unit,
    onAddCare: () -> Unit,
    modifier: Modifier = Modifier,
    petName: String = stringResource(R.string.pet_name),
    profileInfo: String = stringResource(R.string.pet_info),
    healthMemo: String = stringResource(R.string.pet_health_memo),
    photoUri: String? = null,
    onOpenCare: (Int) -> Unit,
    onToggleCompleted: (SavedCareRecord) -> Unit,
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
                completed = todayRecords.count { it.isCompleted },
                total = todayRecords.size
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_care_heading),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onAddCare) {
                    Text(stringResource(R.string.custom_care_add_action))
                }
            }
        }

        if (todayRecords.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.custom_care_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }

        items(
            items = todayRecords,
            key = { record -> record.recordId }
        ) { record ->
            TodayCareCard(
                record = record,
                onClick = { onOpenCare(record.recordId) },
                onToggleCompleted = { onToggleCompleted(record) }
            )
        }
    }
}

@Composable
private fun HomeCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.profile_padding)),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.profile_gap)
            ),
            content = content
        )
    }
}

@Composable
private fun PetProfileCard(
    petName: String,
    profileInfo: String,
    healthMemo: String,
    photoUri: String?,
    completed: Int,
    total: Int
) {
    val colors = MaterialTheme.colorScheme
    val gap = dimensionResource(R.dimen.profile_gap)
    val smallGap = dimensionResource(R.dimen.category_gap)
    val progress = if (total == 0) 0f else completed.toFloat() / total

    HomeCard {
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
                        completed,
                        total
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

@Composable
private fun ConditionSummaryCard(
    recentCondition: String,
    onStartRecord: () -> Unit
) {
    HomeCard {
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
            color = MaterialTheme.colorScheme.onSurfaceVariant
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

    HomeCard {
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
                    color = MaterialTheme.colorScheme.error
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
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TodayCareCard(
    record: SavedCareRecord,
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val categoryLabel = when (record.category) {
        "health" -> stringResource(R.string.category_health)
        "hygiene" -> stringResource(R.string.category_hygiene)
        "exercise" -> stringResource(R.string.category_exercise)
        "meal" -> stringResource(R.string.category_meal)
        else -> record.category
    }

    Card(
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
            Checkbox(
                checked = record.isCompleted,
                onCheckedChange = { onToggleCompleted() }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick),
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
                    text = record.title,
                    style = MaterialTheme.typography.titleMedium
                )

                if (record.memo.isNotBlank()) {
                    Text(
                        text = record.memo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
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
            todayRecords = listOf(
                SavedCareRecord(
                    recordId = 1,
                    careItemId = 0,
                    title = stringResource(R.string.sample_care_walk),
                    category = "exercise",
                    recordDate = "2026-12-12",
                    isCompleted = true
                )
            ),
            onViewRecords = {},
            onAddCare = {},
            onOpenCare = {}
        )
    }
}
 */