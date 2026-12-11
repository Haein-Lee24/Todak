
package com.example.final_2415860.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.final_2415860.data.SavedCareRecord
import com.example.final_2415860.R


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
    val colors = MaterialTheme.colorScheme
    val padding = dimensionResource(R.dimen.screen_padding)
    val gap = dimensionResource(R.dimen.profile_gap)

    val categoryLabel = when (record.category) {
        "health" -> stringResource(R.string.category_health)
        "hygiene" -> stringResource(R.string.category_hygiene)
        "exercise" -> stringResource(R.string.category_exercise)
        "meal" -> stringResource(R.string.category_meal)
        "condition" -> stringResource(R.string.condition_record_title)
        else -> record.category
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = padding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FormBackButton(
                label = stringResource(R.string.back_to_records),
                enabled = !busy,
                onClick = onBackClick
            )

            IconButton(
                onClick = onDeleteClick,
                enabled = !busy
            ) {
                Icon(
                    painter = painterResource(android.R.drawable.ic_menu_delete),
                    contentDescription = stringResource(R.string.delete_record),
                    tint = if (busy) colors.onSurfaceVariant else colors.error
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(gap)
        ) {
            Text(
                text = stringResource(
                    R.string.record_date_category,
                    record.recordDate,
                    categoryLabel
                ),
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary
            )

            Text(
                text = record.title,
                style = MaterialTheme.typography.headlineMedium
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.edit_completed_label),
                    style = MaterialTheme.typography.bodyLarge
                )

                Checkbox(
                    checked = record.isCompleted,
                    onCheckedChange = onCompletedChange,
                    enabled = !busy
                )
            }

            HorizontalDivider()

            OutlinedTextField(
                value = record.memo,
                onValueChange = onMemoChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.record_memo_label)) },
                enabled = !busy,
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
            if (failed) {
                Text(
                    text = stringResource(R.string.record_write_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.error
                )
            }

            Button(
                onClick = onSaveClick,
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.home_button_height)),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(stringResource(R.string.save_record_changes))
            }
        }
    }
}

@Composable
internal fun FormBackButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_form_back),
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary
        )
    }
}