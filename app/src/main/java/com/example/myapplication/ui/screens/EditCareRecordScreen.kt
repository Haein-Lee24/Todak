package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R
import com.example.myapplication.data.SavedCareRecord
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.Alignment

@Composable
fun EditCareRecordScreen(
    record: SavedCareRecord,
    busy: Boolean,
    failed: Boolean,
    onCompletedChange: (Boolean) -> Unit,
    onMemoChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.profile_padding)),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.profile_gap)
        )
    ) {
        TextButton(onClick = onBackClick) {
            Text(stringResource(R.string.back_to_records))
        }

        Text(
            text = record.title,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(text = record.recordDate)
        Text(
            text = stringResource(
                if (record.isCompleted) R.string.record_completed
                else R.string.record_pending
            )
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = record.isCompleted,
                onCheckedChange = onCompletedChange,
                enabled = !busy
            )
            Text(stringResource(R.string.record_completed))
        }

        OutlinedTextField(
            value = record.memo,
            onValueChange = onMemoChange,
            label = { Text(stringResource(R.string.record_memo_label)) },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = onSaveClick, enabled = !busy) {
            Text(stringResource(R.string.save_record_changes))
        }

        TextButton(onClick = onDeleteClick, enabled = !busy) {
            Text(
                text = stringResource(R.string.delete_record),
                color = MaterialTheme.colorScheme.error
            )
        }

        if (failed) {
            Text(
                text = stringResource(R.string.record_write_error),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

