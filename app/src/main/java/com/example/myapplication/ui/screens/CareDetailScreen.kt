package com.example.myapplication.ui.screens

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
import com.example.myapplication.network.CareItemResponse
import androidx.compose.material3.Button

@Composable
fun CareDetailScreen(
    item: CareItemResponse,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaving: Boolean,
    isSaved: Boolean,
    saveFailed: Boolean,
    onAddClick: () -> Unit,
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.profile_padding))
    ) {
        TextButton(onClick = onBackClick) {
            Text(text = stringResource(R.string.back_to_home))
        }

        Text(
            text = when (item.category) {
                "health" -> stringResource(R.string.category_health)
                "hygiene" -> stringResource(R.string.category_hygiene)
                "exercise" -> stringResource(R.string.category_exercise)
                "meal" -> stringResource(R.string.category_meal)
                else -> item.category
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = item.title,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = item.description,
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = stringResource(R.string.care_frequency_label),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = item.frequency,
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = onAddClick,
            enabled = !isSaving && !isSaved
        ) {
            Text(
                text = stringResource(
                    when {
                        isSaving -> R.string.care_saving
                        isSaved -> R.string.care_saved
                        else -> R.string.add_to_today_checklist
                    }
                )
            )
        }

        if (saveFailed) {
            Text(
                text = stringResource(R.string.care_save_error),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
