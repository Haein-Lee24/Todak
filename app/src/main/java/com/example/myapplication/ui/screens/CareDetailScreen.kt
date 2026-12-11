package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.example.myapplication.R
import com.example.myapplication.network.CareItemResponse

@Composable
fun CareDetailScreen(
    item: CareItemResponse,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaving: Boolean,
    isSaved: Boolean,
    saveFailed: Boolean,
    onAddClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val padding = dimensionResource(R.dimen.screen_padding)
    val gap = dimensionResource(R.dimen.profile_gap)
    val backLabel = stringResource(R.string.back_to_home)

    val categoryLabel = when (item.category) {
        "health" -> stringResource(R.string.category_health)
        "hygiene" -> stringResource(R.string.category_hygiene)
        "exercise" -> stringResource(R.string.category_exercise)
        "meal" -> stringResource(R.string.category_meal)
        else -> item.category
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.detail_image_height))
                    .background(colors.secondaryContainer)
            ) {
                FilledTonalIconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(dimensionResource(R.dimen.category_gap))
                ) {
                    Text(
                        text = stringResource(R.string.symbol_back),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.clearAndSetSemantics {
                            contentDescription = backLabel
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(padding),
                verticalArrangement = Arrangement.spacedBy(gap)
            ) {
                Text(
                    text = stringResource(
                        R.string.detail_category_frequency,
                        categoryLabel,
                        item.frequency
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant
                )

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.care_frequency_label),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )

                    Text(
                        text = item.frequency,
                        modifier = Modifier.widthIn(
                            max = dimensionResource(R.dimen.detail_frequency_max_width)
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.category_gap)
            )
        ) {
            if (saveFailed) {
                Text(
                    text = stringResource(R.string.care_save_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.error
                )
            }

            Button(
                onClick = onAddClick,
                enabled = !isSaving && !isSaved,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.home_button_height)),
                shape = MaterialTheme.shapes.medium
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
        }
    }
}
