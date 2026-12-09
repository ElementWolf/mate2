package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.math.ConstraintPredicate
import com.example.math.DomainGraphSpec
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun InteractiveDomainCanvas(
    graphSpec: DomainGraphSpec,
    highlightedConstraintIdx: Int?,
    modifier: Modifier = Modifier
) {
    // -1 means "Intersección Total (Dom f)"
    var selectedFilter by remember(graphSpec) { mutableStateOf(highlightedConstraintIdx ?: -1) }
    var probePoint by remember(graphSpec) { mutableStateOf<Pair<Double, Double>?>(null) }

    LaunchedEffect(highlightedConstraintIdx) {
        if (highlightedConstraintIdx != null) {
            selectedFilter = highlightedConstraintIdx
        }
    }

    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CyberSurface)
            .border(1.dp, CyberBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Filter Chips to toggle individual constraints vs full intersection
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterPill(
                label = "Dom(f) Total",
                selected = selectedFilter == -1,
                accent = NeonCyan,
                testTag = "graph_filter_all",
                onClick = { selectedFilter = -1 }
            )
            graphSpec.constraints.forEachIndexed { idx, constraint ->
                val accent = if (idx == 0) NeonPurple else NeonAmber
                FilterPill(
                    label = constraint.label,
                    selected = selectedFilter == idx,
                    accent = accent,
                    testTag = "graph_filter_$idx",
                    onClick = { selectedFilter = idx }
                )
            }
        }

        val activeConstraints = remember(graphSpec, selectedFilter) {
            if (selectedFilter in graphSpec.constraints.indices) {
                listOf(graphSpec.constraints[selectedFilter])
            } else {
                graphSpec.constraints
            }
        }
        val activeColor = when (selectedFilter) {
            0 -> NeonPurple
            1 -> NeonAmber
            else -> NeonCyan
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.22f)
                .clip(RoundedCornerShape(12.dp))
                .background(CyberBg)
                .testTag("domain_xy_canvas")
                .pointerInput(graphSpec) {
                    detectTapGestures { tap ->
                        val r = graphSpec.range
                        val x = ((tap.x / size.width) * 2f - 1f) * r
                        val y = (1f - (tap.y / size.height) * 2f) * r
                        val rx = (x * 4.0).roundToInt() / 4.0
                        val ry = (y * 4.0).roundToInt() / 4.0
                        probePoint = rx to ry
                    }
                }
        ) {
            val r = graphSpec.range
            val w = size.width
            val h = size.height

            fun toScreenX(x: Float): Float = ((x + r) / (2f * r)) * w
            fun toScreenY(y: Float): Float = ((r - y) / (2f * r)) * h

            // 1. Shade valid domain region via crisp grid cells
            val cols = 72
            val rows = 60
            val cellW = w / cols
            val cellH = h / rows
            val shadeColor = activeColor.copy(alpha = 0.24f)

            for (c in 0 until cols) {
                val x = -r + ((c + 0.5f) / cols) * (2f * r)
                for (row in 0 until rows) {
                    val y = r - ((row + 0.5f) / rows) * (2f * r)
                    val ok = activeConstraints.all { it.isSatisfied(x.toDouble(), y.toDouble()) }
                    if (ok) {
                        drawRect(
                            color = shadeColor,
                            topLeft = Offset(c * cellW, row * cellH),
                            size = Size(cellW + 0.8f, cellH + 0.8f)
                        )
                    }
                }
            }

            // 2. Coordinate grid lines
            val maxInt = r.toInt()
            for (g in -maxInt..maxInt) {
                val sx = toScreenX(g.toFloat())
                val sy = toScreenY(g.toFloat())
                val isAxis = g == 0
                val lineColor = if (isAxis) TextSecondary.copy(alpha = 0.6f) else CyberBorder.copy(alpha = 0.45f)
                val strokeW = if (isAxis) 1.5.dp.toPx() else 0.8.dp.toPx()
                drawLine(lineColor, Offset(sx, 0f), Offset(sx, h), strokeWidth = strokeW)
                drawLine(lineColor, Offset(0f, sy), Offset(w, sy), strokeWidth = strokeW)

                if (g != 0 && g % 2 == 0) {
                    drawTickLabel(textMeasurer, "$g", Offset(sx - 8f, toScreenY(0f) + 4f))
                    drawTickLabel(textMeasurer, "$g", Offset(toScreenX(0f) + 6f, sy - 10f))
                }
            }

            // 3. Draw boundary curves (solid for >=/<=, dashed for >/</!=)
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
            graphSpec.constraints.forEachIndexed { idx, pred ->
                val isFocused = selectedFilter == -1 || selectedFilter == idx
                val baseCurveColor = when {
                    selectedFilter == idx -> activeColor
                    idx == 0 -> NeonPurple
                    else -> NeonAmber
                }
                val curveColor = if (isFocused) baseCurveColor else baseCurveColor.copy(alpha = 0.25f)
                val effect = if (pred.isSolidBoundary) null else dashEffect
                drawConstraintBoundary(
                    pred = pred,
                    range = r,
                    toScreenX = ::toScreenX,
                    toScreenY = ::toScreenY,
                    color = curveColor,
                    pathEffect = effect
                )
            }

            // 4. Probe point indicator if tapped
            probePoint?.let { (px, py) ->
                val sx = toScreenX(px.toFloat())
                val sy = toScreenY(py.toFloat())
                val insideAll = graphSpec.constraints.all { it.isSatisfied(px, py) }
                val dotColor = if (insideAll) NeonCyan else NeonCoral
                drawCircle(color = dotColor.copy(alpha = 0.3f), radius = 14.dp.toPx(), center = Offset(sx, sy))
                drawCircle(color = dotColor, radius = 5.dp.toPx(), center = Offset(sx, sy))
            }
        }

        // Legend & Interactive Probe Status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp, 2.5.dp)
                            .background(NeonCyan)
                    )
                    Text("Sólido (≥ / ≤)", color = TextSecondary, fontSize = 11.sp)
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("- -", color = NeonAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Punteado (> / ≠)", color = TextSecondary, fontSize = 11.sp)
                }
            }

            probePoint?.let { (px, py) ->
                val inside = graphSpec.constraints.all { it.isSatisfied(px, py) }
                val label = if (inside) "(${px}, ${py}) ∈ Dom" else "(${px}, ${py}) ∉ Dom"
                Text(
                    text = label,
                    color = if (inside) NeonCyan else NeonCoral,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            } ?: Text(
                text = "Toca el plano para probar (x,y)",
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

private fun DrawScope.drawTickLabel(measurer: TextMeasurer, text: String, topLeft: Offset) {
    val result = measurer.measure(
        text = text,
        style = TextStyle(
            color = TextMuted,
            fontSize = 9.sp,
            fontFamily = JetBrainsMonoFamily
        )
    )
    if (topLeft.x in 0f..(size.width - 18f) && topLeft.y in 0f..(size.height - 14f)) {
        drawText(result, topLeft = topLeft)
    }
}

private fun DrawScope.drawConstraintBoundary(
    pred: ConstraintPredicate,
    range: Float,
    toScreenX: (Float) -> Float,
    toScreenY: (Float) -> Float,
    color: Color,
    pathEffect: PathEffect?
) {
    val stroke = Stroke(width = 2.5.dp.toPx(), pathEffect = pathEffect)
    val steps = 140
    when (pred) {
        is ConstraintPredicate.ParabolaAbove -> {
            val path = Path()
            var started = false
            for (i in 0..steps) {
                val x = -range + (i.toFloat() / steps) * (2f * range)
                val y = (pred.a * x * x - pred.c).toFloat()
                if (y in (-range * 1.4f)..(range * 1.4f)) {
                    val sx = toScreenX(x)
                    val sy = toScreenY(y)
                    if (!started) {
                        path.moveTo(sx, sy)
                        started = true
                    } else {
                        path.lineTo(sx, sy)
                    }
                } else {
                    started = false
                }
            }
            drawPath(path, color = color, style = stroke)
        }
        is ConstraintPredicate.CircleRegion -> {
            val r = sqrt(pred.rSquared).toFloat()
            val left = toScreenX(-r)
            val right = toScreenX(r)
            val top = toScreenY(r)
            val bottom = toScreenY(-r)
            drawOval(
                color = color,
                topLeft = Offset(left, top),
                size = Size(right - left, bottom - top),
                style = stroke
            )
        }
        is ConstraintPredicate.HalfPlaneAbove -> {
            val x1 = -range
            val y1 = (pred.m * x1 - pred.c).toFloat()
            val x2 = range
            val y2 = (pred.m * x2 - pred.c).toFloat()
            drawLine(
                color = color,
                start = Offset(toScreenX(x1), toScreenY(y1)),
                end = Offset(toScreenX(x2), toScreenY(y2)),
                strokeWidth = 2.5.dp.toPx(),
                pathEffect = pathEffect
            )
        }
        is ConstraintPredicate.AbsVRegion -> {
            val path = Path()
            for (i in 0..steps) {
                val x = -range + (i.toFloat() / steps) * (2f * range)
                val y = (abs(x) + pred.c).toFloat()
                val sx = toScreenX(x)
                val sy = toScreenY(y)
                if (i == 0) path.moveTo(sx, sy) else path.lineTo(sx, sy)
            }
            drawPath(path, color = color, style = stroke)
        }
        is ConstraintPredicate.RationalCircleAxes -> {
            val r = sqrt(pred.rSquared).toFloat()
            val left = toScreenX(-r)
            val right = toScreenX(r)
            val top = toScreenY(r)
            val bottom = toScreenY(-r)
            drawOval(
                color = color,
                topLeft = Offset(left, top),
                size = Size(right - left, bottom - top),
                style = stroke
            )
            // Also draw dashed coordinate axes x=0 and y=0
            drawLine(
                color = color,
                start = Offset(toScreenX(0f), 0f),
                end = Offset(toScreenX(0f), size.height),
                strokeWidth = 2.dp.toPx(),
                pathEffect = pathEffect
            )
            drawLine(
                color = color,
                start = Offset(0f, toScreenY(0f)),
                end = Offset(size.width, toScreenY(0f)),
                strokeWidth = 2.dp.toPx(),
                pathEffect = pathEffect
            )
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) accent.copy(alpha = 0.2f) else CyberBg)
            .border(
                width = 1.dp,
                color = if (selected) accent else CyberBorder,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (selected) accent else TextMuted)
        )
        Text(
            text = label,
            color = if (selected) accent else TextSecondary,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
