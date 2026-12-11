package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R

@Composable
fun AddCareScreen(
    saving: Boolean,
    failed: Boolean,
    onSave: (String, String, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var memo by rememberSaveable { mutableStateOf("") }

    val categories = listOf(
        "health" to R.string.category_health,
        "hygiene" to R.string.category_hygiene,
        "exercise" to R.string.category_exercise,
        "meal" to R.string.category_meal
    )
    val gap = dimensionResource(R.dimen.profile_gap)

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = dimensionResource(R.dimen.screen_padding))
    ) {
        TextButton(onClick = onBack, enabled = !saving) {
            Text(stringResource(R.string.back_to_home))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Text(
                text = stringResource(R.string.custom_care_add),
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.custom_care_name)) },
                singleLine = true,
                enabled = !saving,
                shape = MaterialTheme.shapes.small
            )

            Text(
                text = stringResource(R.string.custom_care_category),
                style = MaterialTheme.typography.titleSmall
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.category_gap)
                )
            ) {
                items(categories) { (value, labelRes) ->
                    FilterChip(
                        selected = category == value,
                        onClick = { category = value },
                        enabled = !saving,
                        label = { Text(stringResource(labelRes)) },
                        shape = MaterialTheme.shapes.small
                    )
                }
            }

            OutlinedTextField(
                value = memo,
                onValueChange = { memo = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.record_memo_label)) },
                minLines = 3,
                enabled = !saving,
                shape = MaterialTheme.shapes.small
            )
        }

        if (failed) {
            Text(
                text = stringResource(R.string.record_write_error),
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = { onSave(title, category, memo) },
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