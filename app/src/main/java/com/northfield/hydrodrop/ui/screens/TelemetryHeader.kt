package com.northfield.hydrodrop.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.hydrodrop.R
import com.northfield.hydrodrop.domain.HydraulicJobInput
import com.northfield.hydrodrop.domain.HydraulicResult
import com.northfield.hydrodrop.ui.WorkbenchTab
import com.northfield.hydrodrop.ui.theme.HydroNumericStyle
import java.util.Locale

@Composable
fun TelemetryTopHeader(
    job: HydraulicJobInput,
    result: HydraulicResult,
    isPro: Boolean,
    onOpenPro: () -> Unit,
    onOpenSettings: () -> Unit,
    onJumpAi: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            HeaderTitleRow(
                jobName = job.name,
                isPro = isPro,
                onOpenPro = onOpenPro,
                onOpenSettings = onOpenSettings,
                onJumpAi = onJumpAi,
            )
            Spacer(modifier = Modifier.height(8.dp))
            KpiMatrixStrip(job = job, result = result)
        }
    }
}

@Composable
private fun HeaderTitleRow(
    jobName: String,
    isPro: Boolean,
    onOpenPro: () -> Unit,
    onOpenSettings: () -> Unit,
    onJumpAi: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.WaterDrop,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = jobName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("header_job_name"),
            )
        }
        Surface(
            color = if (isPro) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .testTag("badge_tier")
                .clickable(onClick = onOpenPro),
        ) {
            Text(
                text = stringResource(if (isPro) R.string.badge_pro else R.string.badge_free),
                style = MaterialTheme.typography.labelMedium,
                color = if (isPro) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
        IconButton(
            onClick = onJumpAi,
            modifier = Modifier.testTag("btn_header_ai"),
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = stringResource(R.string.cd_ai_extract),
                tint = MaterialTheme.colorScheme.secondary,
            )
        }
        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("btn_settings"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.cd_settings),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun KpiMatrixStrip(
    job: HydraulicJobInput,
    result: HydraulicResult,
) {
    val eval = result.selectedEvaluation
    val velSafe = eval.isVelocitySafe
    val psiSafe = eval.isPressureAdequate
    val useTwoByTwo = LocalConfiguration.current.screenWidthDp < 520 || LocalDensity.current.fontScale >= 1.25f

    val wsfuLabel = stringResource(R.string.kpi_wsfu_dfu)
    val wsfuVal = stringResource(
        R.string.kpi_wsfu_dfu_val,
        String.format(Locale.US, "%.1f", result.totalWsfu),
        String.format(Locale.US, "%.0f", result.totalDfu),
    )
    val flowLabel = stringResource(R.string.kpi_flow_gpm)
    val flowVal = stringResource(R.string.kpi_flow_val, String.format(Locale.US, "%.1f", result.demandGpm))
    val velLabel = stringResource(R.string.kpi_velocity_fps)
    val velVal = stringResource(R.string.kpi_velocity_val, String.format(Locale.US, "%.2f", eval.velocityFps))
    val psiLabel = "${job.selectedSize.label} ${stringResource(R.string.kpi_residual_psi)}"
    val psiVal = stringResource(R.string.kpi_residual_val, String.format(Locale.US, "%.0f", eval.residualPsi))

    val velColor = if (velSafe) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
    val psiColor = if (psiSafe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error

    if (useTwoByTwo) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KpiCell(wsfuLabel, wsfuVal, MaterialTheme.colorScheme.primary, "kpi_wsfu_dfu", Modifier.weight(1f))
                KpiCell(flowLabel, flowVal, MaterialTheme.colorScheme.secondary, "kpi_flow_gpm", Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                KpiCell(velLabel, velVal, velColor, "kpi_velocity_fps", Modifier.weight(1f))
                KpiCell(psiLabel, psiVal, psiColor, "kpi_residual_psi", Modifier.weight(1f))
            }
        }
    } else {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            KpiCell(wsfuLabel, wsfuVal, MaterialTheme.colorScheme.primary, "kpi_wsfu_dfu", Modifier.weight(1f))
            KpiCell(flowLabel, flowVal, MaterialTheme.colorScheme.secondary, "kpi_flow_gpm", Modifier.weight(1f))
            KpiCell(velLabel, velVal, velColor, "kpi_velocity_fps", Modifier.weight(1f))
            KpiCell(psiLabel, psiVal, psiColor, "kpi_residual_psi", Modifier.weight(1f))
        }
    }
}

@Composable
private fun KpiCell(
    label: String,
    value: String,
    accentColor: Color,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AnimatedContent(targetState = value, label = "kpi_roll") { displayed ->
                Text(
                    text = displayed,
                    style = HydroNumericStyle.copy(
                        fontSize = MaterialTheme.typography.labelLarge.fontSize,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag(tag),
                )
            }
        }
    }
}

@Composable
fun WorkbenchMatrixNavBar(
    activeTab: WorkbenchTab,
    onSelectTab: (WorkbenchTab) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            WorkbenchNavCell(
                selected = activeTab == WorkbenchTab.FIXTURES,
                label = stringResource(R.string.tab_fixtures),
                icon = Icons.Outlined.GridView,
                tag = "nav_fixtures",
                onClick = { onSelectTab(WorkbenchTab.FIXTURES) },
                modifier = Modifier.weight(1f),
            )
            WorkbenchNavCell(
                selected = activeTab == WorkbenchTab.RISER,
                label = stringResource(R.string.tab_riser),
                icon = Icons.Outlined.Build,
                tag = "nav_riser",
                onClick = { onSelectTab(WorkbenchTab.RISER) },
                modifier = Modifier.weight(1f),
            )
            WorkbenchNavCell(
                selected = activeTab == WorkbenchTab.COMPARE,
                label = stringResource(R.string.tab_compare),
                icon = Icons.AutoMirrored.Outlined.CompareArrows,
                tag = "nav_compare",
                onClick = { onSelectTab(WorkbenchTab.COMPARE) },
                modifier = Modifier.weight(1f),
            )
            WorkbenchNavCell(
                selected = activeTab == WorkbenchTab.TAKEOFF,
                label = stringResource(R.string.tab_takeoff),
                icon = Icons.Outlined.Description,
                tag = "nav_takeoff",
                onClick = { onSelectTab(WorkbenchTab.TAKEOFF) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun WorkbenchNavCell(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            },
        ),
        modifier = modifier
            .testTag(tag)
            .clickable(onClick = onClick),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
