package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.final_2415860.R

@Composable
fun ConditionScreen(
    petName: String,
    appetite: String,
    onAppetiteChange: (String) -> Unit,
    energy: String,
    onEnergyChange: (String) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    isSaving: Boolean,
    saveFailed: Boolean,
    onSave: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val padding = dimensionResource(R.dimen.screen_padding)
    val gap = dimensionResource(R.dimen.profile_gap)

    val summary = stringResource(
        R.string.condition_record_summary,
        appetite.trim(),
        energy.trim()
    )

    val recordMemo = if (note.isBlank()) {
        summary
    } else {
        val noteLine = stringResource(
            R.string.condition_record_note_line,
            note.trim()
        )
        "$summary\n$noteLine"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = padding)
    ) {
        FormBackButton(
            label = stringResource(R.string.back_to_home),
            enabled = !isSaving,
            onClick = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Text(
                text = stringResource(R.string.condition_entry_title, petName),
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = appetite,
                onValueChange = onAppetiteChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.condition_appetite)) },
                enabled = !isSaving,
                singleLine = true,
                shape = MaterialTheme.shapes.small
            )

            OutlinedTextField(
                value = energy,
                onValueChange = onEnergyChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.condition_energy)) },
                enabled = !isSaving,
                singleLine = true,
                shape = MaterialTheme.shapes.small
            )

            OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.condition_note)) },
                enabled = !isSaving,
                minLines = 3,
                shape = MaterialTheme.shapes.small
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = gap),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.category_gap)
            )
        ) {
            if (saveFailed) {
                Text(
                    text = stringResource(R.string.condition_record_save_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.error
                )
            }

            Button(
                onClick = { onSave(recordMemo) },
                enabled = appetite.isNotBlank() && energy.isNotBlank() && !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.home_button_height)),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(stringResource(R.string.condition_record_save))
            }
        }
    }
}