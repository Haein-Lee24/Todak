package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R

enum class ConditionLevel(val labelRes: Int) {
    LOWER(R.string.condition_lower),
    USUAL(R.string.condition_usual),
    HIGHER(R.string.condition_higher)
}

@Composable
fun ConditionScreen(
    petName: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var appetite by rememberSaveable { mutableStateOf<ConditionLevel?>(null) }
    var energy by rememberSaveable { mutableStateOf<ConditionLevel?>(null) }
    var note by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.condition_entry_title, petName),
            style = MaterialTheme.typography.headlineSmall
        )

        ConditionLevelField(
            label = stringResource(R.string.condition_appetite),
            selected = appetite,
            onSelect = { appetite = it }
        )

        ConditionLevelField(
            label = stringResource(R.string.condition_energy),
            selected = energy,
            onSelect = { energy = it }
        )

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text(stringResource(R.string.condition_note)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        TextButton(onClick = onBack) {
            Text(stringResource(R.string.condition_back))
        }
    }
}

@Composable
private fun ConditionLevelField(
    label: String,
    selected: ConditionLevel?,
    onSelect: (ConditionLevel) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, style = MaterialTheme.typography.titleMedium)

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (level in ConditionLevel.entries) {
                FilterChip(
                    selected = selected == level,
                    onClick = { onSelect(level) },
                    label = { Text(stringResource(level.labelRes)) }
                )
            }
        }
    }
}