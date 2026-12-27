package com.northfield.hydrodrop.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.hydrodrop.R
import com.northfield.hydrodrop.domain.HydraulicJobInput
import com.northfield.hydrodrop.domain.HydraulicResult
import com.northfield.hydrodrop.domain.NominalPipeSize
import com.northfield.hydrodrop.domain.PipeMaterial
import com.northfield.hydrodrop.domain.PipeSizeEvaluation
import com.northfield.hydrodrop.ui.theme.HydroNumericStyle
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun RiserWorkbenchScreen(
    job: HydraulicJobInput,
    result: HydraulicResult,
    onSelectMaterial: (PipeMaterial) -> Unit,
    onSelectNominalSize: (NominalPipeSize) -> Unit,
) {
    val selectedEval = result.selectedEvaluation
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            MaterialSelectorCard(
                selectedMaterial = job.material,
                onSelectMaterial = onSelectMaterial,
            )
        }
        item {
            RiserCanvasCard(
                job = job,
                result = result,
                selectedEval = selectedEval,
                onSelectNominalSize = onSelectNominalSize,
            )
        }
        item {
            RiserTelemetryDetailsCard(
                job = job,
                result = result,
                selectedEval = selectedEval,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MaterialSelectorCard(
    selectedMaterial: PipeMaterial,
    onSelectMaterial: (PipeMaterial) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.label_pipe_material),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (material in PipeMaterial.entries) {
                    FilterChip(
                        selected = material == selectedMaterial,
                        onClick = { onSelectMaterial(material) },
                        label = { Text(material.displayName) },
                        modifier = Modifier.testTag("mat_chip_${material.name}"),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RiserCanvasCard(
    job: HydraulicJobInput,
    result: HydraulicResult,
    selectedEval: PipeSizeEvaluation,
    onSelectNominalSize: (NominalPipeSize) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val sizes = NominalPipeSize.entries
    val selectedIndex = sizes.indexOf(job.selectedSize).coerceAtLeast(0)
    val animatedVelRatio by animateFloatAsState(
        targetValue = (selectedEval.velocityFps / 12.0).toFloat().coerceIn(0.05f, 1.0f),
        animationSpec = spring(),
        label = "vel_ratio",
    )

    val a11ySummary = stringResource(
        R.string.riser_canvas_a11y,
        job.selectedSize.label,
        String.format(Locale.US, "%.2f", selectedEval.velocityFps),
        String.format(Locale.US, "%.1f", selectedEval.residualPsi),
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val safeColor = MaterialTheme.colorScheme.secondary
    val warnColor = MaterialTheme.colorScheme.tertiary
    val errorColor = MaterialTheme.colorScheme.error
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val riserBg = MaterialTheme.colorScheme.surfaceContainer

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.riser_canvas_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.riser_canvas_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .testTag("riser_schematic_canvas")
                    .semantics { contentDescription = a11ySummary }
                    .pointerInput(sizes) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width) * (sizes.size - 1))
                                .roundToInt()
                                .coerceIn(0, sizes.lastIndex)
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectNominalSize(sizes[idx])
                        }
                    }
                    .pointerInput(sizes) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val idx = ((change.position.x / size.width) * (sizes.size - 1))
                                .roundToInt()
                                .coerceIn(0, sizes.lastIndex)
                            if (sizes[idx] != job.selectedSize) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectNominalSize(sizes[idx])
                            }
                        }
                    },
            ) {
                drawRoundRect(
                    color = riserBg,
                    cornerRadius = CornerRadius(24f, 24f),
                    size = size,
                )
                val dividerY = size.height * 0.48f
                drawLine(
                    color = gridColor,
                    start = Offset(16f, dividerY),
                    end = Offset(size.width - 16f, dividerY),
                    strokeWidth = 2f,
                )
                drawRiserBranches(
                    selectedEval = selectedEval,
                    coldRatio = (result.coldGpm / max(1.0, result.demandGpm)).toFloat()
                        .coerceIn(0.2f, 1.0f) * animatedVelRatio,
                    hotRatio = (result.hotGpm / max(1.0, result.demandGpm)).toFloat()
                        .coerceIn(0.15f, 1.0f) * animatedVelRatio,
                    mainRatio = animatedVelRatio,
                    primaryColor = primaryColor,
                    safeColor = safeColor,
                    warnColor = warnColor,
                    errorColor = errorColor,
                    gridColor = gridColor,
                )
                drawHeadLossCurve(
                    evaluations = result.allSizeEvaluations,
                    selectedIndex = selectedIndex,
                    dividerY = dividerY,
                    primaryColor = primaryColor,
                    safeColor = safeColor,
                    errorColor = errorColor,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.label_scrubber_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (size in sizes) {
                    FilterChip(
                        selected = size == job.selectedSize,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectNominalSize(size)
                        },
                        label = { Text(text = size.label, style = HydroNumericStyle) },
                        modifier = Modifier.testTag("size_chip_${size.name}"),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawRiserBranches(
    selectedEval: PipeSizeEvaluation?,
    coldRatio: Float,
    hotRatio: Float,
    mainRatio: Float,
    primaryColor: Color,
    safeColor: Color,
    warnColor: Color,
    errorColor: Color,
    gridColor: Color,
) {
    val mainBarColor = when {
        selectedEval == null || selectedEval.isVelocitySafe -> safeColor
        selectedEval.velocityFps > 9.5 -> errorColor
        else -> warnColor
    }
    val trunkX = size.width * 0.14f
    val branchEndX = size.width * 0.88f
    val branchYs = listOf(size.height * 0.14f, size.height * 0.27f, size.height * 0.40f)
    val ratios = listOf(mainRatio, coldRatio, hotRatio)
    val colors = listOf(mainBarColor, primaryColor, warnColor)

    drawLine(
        color = primaryColor,
        start = Offset(trunkX, branchYs.first()),
        end = Offset(trunkX, branchYs.last()),
        strokeWidth = 8f,
        cap = StrokeCap.Round,
    )
    branchYs.forEachIndexed { idx, y ->
        drawLine(
            color = gridColor,
            start = Offset(trunkX, y),
            end = Offset(branchEndX, y),
            strokeWidth = 10f,
            cap = StrokeCap.Round,
        )
        val fillEnd = trunkX + (branchEndX - trunkX) * ratios[idx].coerceIn(0.08f, 1.0f)
        drawLine(
            color = colors[idx],
            start = Offset(trunkX, y),
            end = Offset(fillEnd, y),
            strokeWidth = 10f,
            cap = StrokeCap.Round,
        )
        drawCircle(color = colors[idx], radius = 7f, center = Offset(trunkX, y))
    }
}

private fun DrawScope.drawHeadLossCurve(
    evaluations: List<PipeSizeEvaluation>,
    selectedIndex: Int,
    dividerY: Float,
    primaryColor: Color,
    safeColor: Color,
    errorColor: Color,
) {
    if (evaluations.isEmpty()) return
    val curveTop = dividerY + 22f
    val curveBottom = size.height - 20f
    val curveLeft = 28f
    val curveRight = size.width - 28f
    val maxLoss = evaluations.maxOf { it.frictionLossPsi }.coerceAtLeast(1.0)
    val stepX = (curveRight - curveLeft) / (evaluations.size - 1).coerceAtLeast(1)

    val path = Path()
    val points = evaluations.mapIndexed { idx, eval ->
        val x = curveLeft + idx * stepX
        val normY = (eval.frictionLossPsi / maxLoss).toFloat().coerceIn(0f, 1f)
        Offset(x, curveBottom - normY * (curveBottom - curveTop))
    }
    points.forEachIndexed { idx, pt ->
        if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
    }
    drawPath(path = path, color = primaryColor, style = Stroke(width = 5f, cap = StrokeCap.Round))

    points.forEachIndexed { idx, pt ->
        val nodeColor = if (evaluations[idx].isVelocitySafe) safeColor else errorColor
        val isSelected = idx == selectedIndex
        if (isSelected) {
            drawLine(
                color = nodeColor.copy(alpha = 0.45f),
                start = Offset(pt.x, curveTop - 8f),
                end = Offset(pt.x, curveBottom + 6f),
                strokeWidth = 3f,
            )
            drawCircle(color = nodeColor.copy(alpha = 0.25f), radius = 18f, center = pt)
        }
        drawCircle(color = nodeColor, radius = if (isSelected) 9f else 6f, center = pt)
    }
}

@Composable
private fun RiserTelemetryDetailsCard(
    job: HydraulicJobInput,
    result: HydraulicResult,
    selectedEval: PipeSizeEvaluation,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.label_nominal_size, job.selectedSize.label),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.testTag("riser_selected_size"),
                )
                Text(
                    text = stringResource(
                        if (selectedEval.isVelocitySafe) {
                            R.string.status_laminar_safe
                        } else {
                            R.string.status_erosion_warn
                        },
                    ),
                    style = HydroNumericStyle.copy(fontWeight = FontWeight.Bold),
                    color = if (selectedEval.isVelocitySafe) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    modifier = Modifier.testTag("riser_velocity_badge"),
                )
            }
            Text(
                text = stringResource(
                    R.string.label_friction_loss,
                    String.format(Locale.US, "%.2f", selectedEval.frictionLossPsi),
                    String.format(Locale.US, "%.2f", selectedEval.frictionPer100FtPsi),
                ),
                style = HydroNumericStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("riser_friction_text"),
            )
            Text(
                text = stringResource(
                    R.string.label_static_loss,
                    String.format(Locale.US, "%.2f", result.staticHeadLossPsi),
                    String.format(Locale.US, "%.1f", result.equivalentFittingFt),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(
                    R.string.label_dwv_sizing,
                    result.recommendedDwvSize,
                    result.maxDwvDfuCapacity.toString(),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("riser_dwv_text"),
            )
        }
    }
}
