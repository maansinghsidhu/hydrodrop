package com.northfield.hydrodrop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.hydrodrop.R
import com.northfield.hydrodrop.data.local.HydraulicJobEntity
import com.northfield.hydrodrop.domain.HydraulicJobInput
import com.northfield.hydrodrop.domain.HydraulicResult
import com.northfield.hydrodrop.domain.MaterialComparisonRow
import com.northfield.hydrodrop.ui.theme.HydroNumericStyle
import java.util.Locale

@Composable
fun CompareJobsScreen(
    job: HydraulicJobInput,
    result: HydraulicResult,
    savedJobs: List<HydraulicJobEntity>,
    isPro: Boolean,
    onUpdateValveCv: (Double) -> Unit,
    onSaveJobAs: (String) -> Unit,
    onLoadJob: (HydraulicJobEntity) -> Unit,
    onDeleteJob: (String) -> Unit,
    onOpenPro: () -> Unit,
) {
    var newJobName by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<HydraulicJobEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            MaterialComparisonCard(
                demandGpm = result.demandGpm,
                rows = result.materialComparison,
                isPro = isPro,
                onOpenPro = onOpenPro,
            )
        }
        item {
            ValvePresetCard(
                valveCv = job.valveCv,
                valveLossPsi = result.valveLossPsi,
                isPro = isPro,
                onUpdateValveCv = onUpdateValveCv,
                onOpenPro = onOpenPro,
            )
        }
        item {
            SaveJobCard(
                jobName = newJobName,
                onJobNameChange = { newJobName = it },
                onSave = {
                    onSaveJobAs(newJobName)
                    newJobName = ""
                },
            )
        }
        item {
            Text(
                text = stringResource(R.string.section_saved_jobs),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        items(savedJobs, key = { it.id }) { entity ->
            SavedJobRow(
                entity = entity,
                isActive = entity.id == job.id,
                onSelect = { onLoadJob(entity) },
                onRequestDelete = { deleteTarget = entity },
            )
        }
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            jobName = target.name,
            onConfirm = {
                onDeleteJob(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun MaterialComparisonCard(
    demandGpm: Double,
    rows: List<MaterialComparisonRow>,
    isPro: Boolean,
    onOpenPro: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.compare_matrix_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(
                    R.string.compare_matrix_subtitle,
                    String.format(Locale.US, "%.1f", demandGpm),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.col_material),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(1.7f),
                )
                Text(
                    text = stringResource(R.string.col_rec_size),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(0.9f),
                )
                Text(
                    text = stringResource(R.string.col_velocity),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(0.9f),
                )
                Text(
                    text = stringResource(R.string.col_loss),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(0.9f),
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            val visibleRows = if (isPro) rows else rows.take(2)
            visibleRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = row.material.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1.7f),
                    )
                    Text(
                        text = row.recommendedSize.label,
                        style = HydroNumericStyle,
                        modifier = Modifier.weight(0.9f),
                    )
                    Text(
                        text = String.format(Locale.US, "%.2f", row.velocityFps),
                        style = HydroNumericStyle,
                        color = if (row.isCompliant) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        modifier = Modifier.weight(0.9f),
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f", row.frictionLossPsi),
                        style = HydroNumericStyle,
                        modifier = Modifier.weight(0.9f),
                    )
                }
            }
            if (!isPro) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onOpenPro,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_unlock_compare"),
                ) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.pro_lock_compare))
                }
            }
        }
    }
}

@Composable
private fun ValvePresetCard(
    valveCv: Double,
    valveLossPsi: Double,
    isPro: Boolean,
    onUpdateValveCv: (Double) -> Unit,
    onOpenPro: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.section_valve_presets),
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            R.string.label_valve_cv,
                            String.format(Locale.US, "%.1f", valveCv),
                        ),
                        style = HydroNumericStyle,
                    )
                    Text(
                        text = stringResource(
                            R.string.label_valve_drop,
                            String.format(Locale.US, "%.2f", valveLossPsi),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { if (isPro) onUpdateValveCv(valveCv - 2.0) else onOpenPro() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_cv_minus"),
                ) {
                    Icon(Icons.Outlined.Remove, contentDescription = "-")
                }
                IconButton(
                    onClick = { if (isPro) onUpdateValveCv(valveCv + 2.0) else onOpenPro() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_cv_plus"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "+")
                }
            }
        }
    }
}

@Composable
private fun SaveJobCard(
    jobName: String,
    onJobNameChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = jobName,
                onValueChange = onJobNameChange,
                singleLine = true,
                label = { Text(stringResource(R.string.label_job_name_hint)) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_job_name"),
            )
            Button(
                onClick = onSave,
                enabled = jobName.isNotBlank(),
                modifier = Modifier.testTag("btn_save_job"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@Composable
private fun SavedJobRow(
    entity: HydraulicJobEntity,
    isActive: Boolean,
    onSelect: () -> Unit,
    onRequestDelete: () -> Unit,
) {
    Surface(
        color = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entity.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%.1f WSFU · %.0f DFU · %s",
                        entity.totalWsfu,
                        entity.totalDfu,
                        entity.recommendedSizeLabel,
                    ),
                    style = HydroNumericStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onRequestDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_delete_job_${entity.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.action_delete_job),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ConfirmDeleteDialog(
    jobName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.dialog_delete_title)) },
        text = { Text(stringResource(R.string.dialog_delete_body, jobName)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag("btn_confirm_delete"),
            ) {
                Text(stringResource(R.string.action_confirm_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
