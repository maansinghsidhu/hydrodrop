package com.northfield.hydrodrop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.hydrodrop.R
import com.northfield.hydrodrop.domain.BranchType
import com.northfield.hydrodrop.domain.FixtureType
import com.northfield.hydrodrop.domain.HydraulicJobInput
import com.northfield.hydrodrop.domain.SupplySystemType
import com.northfield.hydrodrop.ui.theme.HydroNumericStyle
import java.util.Locale

@Composable
fun FixturesWorkbenchScreen(
    job: HydraulicJobInput,
    onStepFixture: (FixtureType, Int) -> Unit,
    onClearFixtures: () -> Unit,
    onLoadSample: () -> Unit,
    onSystemTypeChange: (SupplySystemType) -> Unit,
    onBranchTypeChange: (BranchType) -> Unit,
    onUpdateLineParams: (
        staticPsi: Double?,
        elevationFt: Double?,
        lengthFt: Double?,
        fittingPct: Double?,
    ) -> Unit,
    onOpenImportDialog: () -> Unit,
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val columns = if (screenWidth >= 680) 3 else 2
    val fixtureRows = FixtureType.entries.chunked(columns)
    val totalCount = job.fixtureCounts.values.sum()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fixtures_list"),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            SystemBranchSelectorCard(
                job = job,
                onSystemTypeChange = onSystemTypeChange,
                onBranchTypeChange = onBranchTypeChange,
            )
        }
        item {
            LineParametersMatrixCard(job = job, onUpdateLineParams = onUpdateLineParams)
        }
        item {
            MatrixSectionHeader(
                onOpenImportDialog = onOpenImportDialog,
                onClearFixtures = onClearFixtures,
            )
        }
        if (totalCount == 0) {
            item { EmptyFixtureMatrixCard(onLoadSample = onLoadSample) }
        }
        items(fixtureRows.size) { rowIndex ->
            val rowFixtures = fixtureRows[rowIndex]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (fixture in rowFixtures) {
                    FixtureMatrixTile(
                        fixture = fixture,
                        count = job.fixtureCounts[fixture] ?: 0,
                        onStep = { delta -> onStepFixture(fixture, delta) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(columns - rowFixtures.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatrixSectionHeader(
    onOpenImportDialog: () -> Unit,
    onClearFixtures: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = stringResource(R.string.section_fixture_matrix),
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            TextButton(
                onClick = onOpenImportDialog,
                modifier = Modifier.testTag("btn_open_import"),
            ) {
                Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.action_import_text))
            }
            TextButton(
                onClick = onClearFixtures,
                modifier = Modifier.testTag("btn_clear_fixtures"),
            ) {
                Text(stringResource(R.string.action_reset_fixtures))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SystemBranchSelectorCard(
    job: HydraulicJobInput,
    onSystemTypeChange: (SupplySystemType) -> Unit,
    onBranchTypeChange: (BranchType) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.section_supply_system),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FilterChip(
                    selected = job.systemType == SupplySystemType.FLUSH_TANK,
                    onClick = { onSystemTypeChange(SupplySystemType.FLUSH_TANK) },
                    label = { Text(stringResource(R.string.system_flush_tank)) },
                    modifier = Modifier.testTag("chip_flush_tank"),
                )
                FilterChip(
                    selected = job.systemType == SupplySystemType.FLUSH_VALVE,
                    onClick = { onSystemTypeChange(SupplySystemType.FLUSH_VALVE) },
                    label = { Text(stringResource(R.string.system_flush_valve)) },
                    modifier = Modifier.testTag("chip_flush_valve"),
                )
                FilterChip(
                    selected = job.branchType == BranchType.COLD,
                    onClick = { onBranchTypeChange(BranchType.COLD) },
                    label = { Text(stringResource(R.string.branch_cold, "8")) },
                    modifier = Modifier.testTag("chip_branch_cold"),
                )
                FilterChip(
                    selected = job.branchType == BranchType.HOT,
                    onClick = { onBranchTypeChange(BranchType.HOT) },
                    label = { Text(stringResource(R.string.branch_hot, "5")) },
                    modifier = Modifier.testTag("chip_branch_hot"),
                )
                FilterChip(
                    selected = job.branchType == BranchType.DWV,
                    onClick = { onBranchTypeChange(BranchType.DWV) },
                    label = { Text(stringResource(R.string.branch_dwv)) },
                    modifier = Modifier.testTag("chip_branch_dwv"),
                )
            }
        }
    }
}

@Composable
private fun LineParametersMatrixCard(
    job: HydraulicJobInput,
    onUpdateLineParams: (
        staticPsi: Double?,
        elevationFt: Double?,
        lengthFt: Double?,
        fittingPct: Double?,
    ) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.section_pipe_parameters),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ParamStepperCell(
                    label = stringResource(R.string.label_supply_psi),
                    valueText = String.format(Locale.US, "%.0f", job.staticSupplyPsi),
                    onMinus = { onUpdateLineParams(job.staticSupplyPsi - 5.0, null, null, null) },
                    onPlus = { onUpdateLineParams(job.staticSupplyPsi + 5.0, null, null, null) },
                    tagPrefix = "param_psi",
                    modifier = Modifier.weight(1f),
                )
                ParamStepperCell(
                    label = stringResource(R.string.label_elevation_ft),
                    valueText = String.format(Locale.US, "%.0f", job.elevationGainFt),
                    onMinus = { onUpdateLineParams(null, job.elevationGainFt - 2.0, null, null) },
                    onPlus = { onUpdateLineParams(null, job.elevationGainFt + 2.0, null, null) },
                    tagPrefix = "param_elev",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ParamStepperCell(
                    label = stringResource(R.string.label_length_ft),
                    valueText = String.format(Locale.US, "%.0f", job.developedLengthFt),
                    onMinus = { onUpdateLineParams(null, null, job.developedLengthFt - 10.0, null) },
                    onPlus = { onUpdateLineParams(null, null, job.developedLengthFt + 10.0, null) },
                    tagPrefix = "param_len",
                    modifier = Modifier.weight(1f),
                )
                ParamStepperCell(
                    label = stringResource(R.string.label_fitting_pct),
                    valueText = String.format(Locale.US, "%.0f%%", job.fittingAllowancePct),
                    onMinus = { onUpdateLineParams(null, null, null, job.fittingAllowancePct - 5.0) },
                    onPlus = { onUpdateLineParams(null, null, null, job.fittingAllowancePct + 5.0) },
                    tagPrefix = "param_fit",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ParamStepperCell(
    label: String,
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(
                    onClick = onMinus,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${tagPrefix}_minus"),
                ) {
                    Icon(Icons.Outlined.Remove, contentDescription = "-")
                }
                Text(
                    text = valueText,
                    style = HydroNumericStyle.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("${tagPrefix}_val"),
                )
                IconButton(
                    onClick = onPlus,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${tagPrefix}_plus"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "+")
                }
            }
        }
    }
}

@Composable
private fun FixtureMatrixTile(
    fixture: FixtureType,
    count: Int,
    onStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(fixture.labelRes())
    Surface(
        color = if (count > 0) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (count > 0) 1.5.dp else 1.dp,
            color = if (count > 0) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            },
        ),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(
                    R.string.fixture_wsfu_dfu_meta,
                    String.format(Locale.US, "%.1f", fixture.wsfu),
                    String.format(Locale.US, "%.0f", fixture.dfu),
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FixtureCounterControls(fixture = fixture, title = title, count = count, onStep = onStep)
        }
    }
}

@Composable
private fun FixtureCounterControls(
    fixture: FixtureType,
    title: String,
    count: Int,
    onStep: (Int) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onStep(-1)
            },
            enabled = count > 0,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .size(48.dp)
                .testTag("fix_minus_${fixture.name}"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Remove,
                contentDescription = stringResource(R.string.cd_decrement_fixture, title),
            )
        }
        Text(
            text = count.toString(),
            style = HydroNumericStyle.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 2.dp)
                .testTag("fix_count_${fixture.name}"),
        )
        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onStep(1)
            },
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .size(48.dp)
                .testTag("fix_plus_${fixture.name}"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = stringResource(R.string.cd_increment_fixture, title),
            )
        }
    }
}

@Composable
private fun EmptyFixtureMatrixCard(onLoadSample: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_matrix_card"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = stringResource(R.string.empty_matrix_title), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.empty_matrix_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onLoadSample,
                modifier = Modifier.testTag("btn_load_sample"),
            ) {
                Text(stringResource(R.string.cta_load_sample_bath))
            }
        }
    }
}
