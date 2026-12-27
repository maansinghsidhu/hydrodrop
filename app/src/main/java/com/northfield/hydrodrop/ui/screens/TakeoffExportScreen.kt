package com.northfield.hydrodrop.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.hydrodrop.R
import com.northfield.hydrodrop.data.ai.AiExtractionResult
import com.northfield.hydrodrop.data.cloud.CloudSyncState
import com.northfield.hydrodrop.domain.HydraulicJobInput
import com.northfield.hydrodrop.domain.HydraulicResult
import com.northfield.hydrodrop.ui.theme.HydroNumericStyle
import java.util.Locale

@Composable
fun TakeoffExportScreen(
    job: HydraulicJobInput,
    result: HydraulicResult,
    isPro: Boolean,
    isAiBusy: Boolean,
    aiResult: AiExtractionResult?,
    cloudSync: CloudSyncState,
    onShareText: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenImport: () -> Unit,
    onRunAiAudit: (String, Uri?) -> Unit,
    onSyncNow: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var aiNotes by remember { mutableStateOf("") }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
            onRunAiAudit(aiNotes, uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            TakeoffBomCard(
                job = job,
                result = result,
                onShareText = onShareText,
                onExportCsv = onExportCsv,
                onExportPdf = onExportPdf,
                onOpenImport = onOpenImport,
            )
        }
        item {
            AiExtractorCard(
                notes = aiNotes,
                onNotesChange = { aiNotes = it },
                isBusy = isAiBusy,
                aiResult = aiResult,
                onPickImage = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                onRunAudit = { onRunAiAudit(aiNotes, pickedImageUri) },
            )
        }
        item {
            CloudSyncQuickCard(
                cloudSync = cloudSync,
                isPro = isPro,
                onSyncNow = onSyncNow,
                onOpenSettings = onOpenSettings,
            )
        }
    }
}

@Composable
private fun TakeoffBomCard(
    job: HydraulicJobInput,
    result: HydraulicResult,
    onShareText: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenImport: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.takeoff_bom_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(
                    R.string.takeoff_pipe_line,
                    job.material.displayName,
                    job.selectedSize.label,
                    String.format(Locale.US, "%.0f", job.developedLengthFt),
                ),
                style = HydroNumericStyle,
                modifier = Modifier.testTag("takeoff_pipe_summary"),
            )
            Text(
                text = stringResource(
                    R.string.takeoff_fittings_line,
                    result.estimatedElbows,
                    result.estimatedTees,
                    result.estimatedValves,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("takeoff_fittings_summary"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onShareText,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_share_text"),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_share_text))
                }
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_csv"),
                ) {
                    Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_export_csv))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_pdf"),
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_export_pdf))
                }
                OutlinedButton(
                    onClick = onOpenImport,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_takeoff_import"),
                ) {
                    Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_import_text))
                }
            }
        }
    }
}

@Composable
private fun AiExtractorCard(
    notes: String,
    onNotesChange: (String) -> Unit,
    isBusy: Boolean,
    aiResult: AiExtractionResult?,
    onPickImage: () -> Unit,
    onRunAudit: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.ai_section_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.ai_section_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = notes,
                onValueChange = onNotesChange,
                minLines = 2,
                maxLines = 4,
                label = { Text(stringResource(R.string.ai_notes_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ai_notes"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPickImage,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ai_pick_image"),
                ) {
                    Icon(Icons.Outlined.ImageSearch, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.ai_pick_image))
                }
                Button(
                    onClick = onRunAudit,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ai_run_audit"),
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.ai_run_audit))
                }
            }
            if (isBusy) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(
                        text = stringResource(R.string.ai_loading),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            aiResult?.let { res ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_result_box"),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = stringResource(
                                if (res.usedLiveGemini) R.string.ai_live_badge else R.string.ai_preview_badge,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = res.auditSummary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudSyncQuickCard(
    cloudSync: CloudSyncState,
    isPro: Boolean,
    onSyncNow: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.sync_section_title),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = if (cloudSync.signedInEmail != null) {
                    stringResource(R.string.sync_signed_in, cloudSync.signedInEmail)
                } else {
                    stringResource(R.string.sync_signed_out)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = if (isPro && cloudSync.signedInEmail != null) onSyncNow else onOpenSettings,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_takeoff_sync"),
                ) {
                    Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        stringResource(
                            if (cloudSync.signedInEmail != null) R.string.action_sync_now else R.string.settings_title,
                        ),
                    )
                }
            }
        }
    }
}
