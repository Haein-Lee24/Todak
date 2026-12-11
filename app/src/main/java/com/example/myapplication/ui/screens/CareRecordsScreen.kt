package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R

@Composable
fun CareRecordsScreen(
    uiState: CareRecordsUiState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onBackClick: () -> Unit,
    onRecordClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val padding = dimensionResource(R.dimen.profile_padding)
    val gap = dimensionResource(R.dimen.profile_gap)

    Column(
        modifier = modifier.fillMaxSize().padding(padding),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        TextButton(onClick = onBackClick) {
            Text(stringResource(R.string.back_to_home))
        }

        Text(
            text = stringResource(R.string.view_all_records),
            style = MaterialTheme.typography.headlineSmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onPreviousDay) {
                Text(stringResource(R.string.records_previous_day))
            }
            Text(
                text = uiState.date,
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(onClick = onNextDay) {
                Text(stringResource(R.string.records_next_day))
            }
        }

        if (uiState.records.isEmpty()) {
            Text(stringResource(R.string.records_empty))
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(gap)) {
                items(uiState.records, key = { it.recordId }) { record ->
                    Card(
                        onClick = { onRecordClick(record.recordId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(padding)) {
                            Text(
                                text = record.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(
                                    if (record.isCompleted) R.string.record_completed
                                    else R.string.record_pending
                                )
                            )
                            if (record.memo.isNotBlank()) {
                                Text(text = record.memo)
                            }
                        }
                    }
                }
            }
        }
    }
}

