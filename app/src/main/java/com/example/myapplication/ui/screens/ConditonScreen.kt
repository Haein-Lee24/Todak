package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
fun ConditionScreen(
    petName: String,
    isSaving: Boolean,
    saveFailed: Boolean,
    onSave: (String) -> Unit,
    onBack: () -> Unit
)  {
    var appetite by rememberSaveable { mutableStateOf("") }
    var energy by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    val summary = stringResource(
        R.string.condition_record_summary,
        appetite.trim(),
        energy.trim()
    )

    val recordMemo = if (note.isBlank()) {
        summary
    } else {
        summary + "\n" + stringResource(R.string.condition_record_note_line, note.trim())
    }


    Column {
        Text(text = stringResource(R.string.condition_entry_title, petName))

        OutlinedTextField(
            value = appetite,
            onValueChange = { appetite = it },
            label = { Text(stringResource(R.string.condition_appetite)) },
            singleLine = true
        )

        OutlinedTextField(
            value = energy,
            onValueChange = { energy = it },
            label = { Text(stringResource(R.string.condition_energy)) },
            singleLine = true
        )

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text(stringResource(R.string.condition_note)) },
            minLines = 2
        )

        Button(
            onClick = { onSave(recordMemo) },
            enabled = appetite.isNotBlank() && energy.isNotBlank() && !isSaving
        ) {
            Text(stringResource(R.string.condition_record_save))
        }

        if (saveFailed) {
            Text(stringResource(R.string.condition_record_save_error))
        }

        Button(onClick = onBack) {
            Text(text = stringResource(R.string.condition_back))
        }
    }
}