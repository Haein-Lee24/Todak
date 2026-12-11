package com.example.final_2415860.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import com.example.final_2415860.R


@Composable
fun CareRecordsScreen(
    uiState: CareRecordsUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onBackClick: () -> Unit,
    onRecordClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val padding = dimensionResource(R.dimen.screen_padding)
    val gap = dimensionResource(R.dimen.profile_gap)
    val smallGap = dimensionResource(R.dimen.category_gap)
    val petName = stringResource(R.string.pet_name)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = padding),
        verticalArrangement = Arrangement.spacedBy(smallGap)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(smallGap)
        ) {
            RecordNavigationButton(
                symbol = stringResource(R.string.symbol_home),
                label = stringResource(R.string.back_to_home),
                onClick = onBackClick
            )

            Text(
                text = stringResource(R.string.records_pet_day, petName),
                style = MaterialTheme.typography.headlineMedium
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RecordNavigationButton(
                symbol = stringResource(R.string.symbol_previous),
                label = stringResource(R.string.records_previous_day),
                onClick = onPreviousDay
            )

            Text(
                text = uiState.date,
                style = MaterialTheme.typography.titleMedium
            )

            RecordNavigationButton(
                symbol = stringResource(R.string.symbol_next),
                label = stringResource(R.string.records_next_day),
                onClick = onNextDay
            )
        }

        HorizontalDivider()

        if (uiState.records.isEmpty()) {
            Text(
                text = stringResource(R.string.records_empty),
                modifier = Modifier.padding(vertical = padding),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = padding)
            ) {
                items(
                    items = uiState.records,
                    key = { record -> record.recordId }
                ) { record ->
                    val statusLabel = stringResource(
                        if (record.isCompleted) R.string.record_completed
                        else R.string.record_pending
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onRecordClick(record.recordId) }
                            .semantics { stateDescription = statusLabel }
                            .padding(vertical = padding),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        Checkbox(
                            checked = record.isCompleted,
                            onCheckedChange = null
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(smallGap)
                        ) {
                            Text(
                                text = record.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (record.memo.isNotBlank()) {
                                Text(
                                    text = record.memo.lineSequence()
                                        .joinToString(" "),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun RecordNavigationButton(
    symbol: String,
    label: String,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = label
            }
        )
    }
}