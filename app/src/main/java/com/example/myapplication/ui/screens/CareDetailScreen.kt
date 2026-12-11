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

@Composable
fun CareDetailScreen(
    item: CareItem,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.profile_padding))
    ) {
        TextButton(onClick = onBackClick) {
            Text(text = stringResource(R.string.back_to_home))
        }

        Text(
            text = stringResource(item.categoryRes),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = stringResource(item.titleRes),
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = stringResource(item.descriptionRes),
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = stringResource(R.string.care_frequency_label),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = stringResource(item.frequencyRes),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}