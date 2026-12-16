package com.leilani.avance.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Línea simple. points = (etiqueta, valor). */
@Composable
fun LineChart(points: List<Pair<String, Double>>, color: Color, unit: String, height: Int = 120) {
    if (points.size < 2) {
        T(if (points.isEmpty()) "Aún no hay datos." else "Registra al menos 2 veces para ver la gráfica.", 12.sp, Muted, modifier = Modifier.padding(vertical = 10.dp))
        points.firstOrNull()?.let { T("${it.first}: ${fmtV(it.second)} $unit", 13.sp, bold = true) }
        return
    }
    val min = points.minOf { it.second }
    val max = points.maxOf { it.second }
    val span = (max - min).takeIf { it > 0 } ?: 1.0
    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        T("${fmtV(max)}", 10.sp, Muted, modifier = Modifier.weight(1f))
    }
    Canvas(Modifier.fillMaxWidth().height(height.dp).padding(vertical = 6.dp)) {
        val w = size.width
        val h = size.height
        for (k in 0..2) drawLine(CardBorder, Offset(0f, h * k / 2), Offset(w, h * k / 2), 1f)
        val step = w / (points.size - 1)
        val path = Path()
        points.forEachIndexed { i, p ->
            val x = i * step
            val y = (h - ((p.second - min) / span * h)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(3.dp.toPx()))
        points.forEachIndexed { i, p ->
            val y = (h - ((p.second - min) / span * h)).toFloat()
            drawCircle(color, if (i == points.lastIndex) 5.dp.toPx() else 3.dp.toPx(), Offset(i * step, y))
        }
    }
    Row(Modifier.fillMaxWidth()) {
        T("${points.first().first}  ·  min ${fmtV(min)}", 10.sp, Muted, modifier = Modifier.weight(1f))
        T("${points.last().first}: ${fmtV(points.last().second)} $unit", 12.sp, bold = true, align = TextAlign.End)
    }
}

/** Barras con línea de meta. */
@Composable
fun BarChart(bars: List<Pair<String, Double>>, color: Color, goal: Double?, height: Int = 100) {
    if (bars.isEmpty()) { T("Aún no hay datos.", 12.sp, Muted, modifier = Modifier.padding(vertical = 10.dp)); return }
    val max = maxOf(bars.maxOf { it.second }, goal ?: 0.0) * 1.08
    Canvas(Modifier.fillMaxWidth().height(height.dp).padding(top = 8.dp)) {
        val w = size.width
        val h = size.height
        val slot = w / bars.size
        val bw = slot * 0.62f
        bars.forEachIndexed { i, b ->
            val bh = (b.second / max * h).toFloat()
            drawRoundRect(
                color.copy(alpha = if (i == bars.lastIndex) 1f else 0.55f),
                Offset(i * slot + (slot - bw) / 2, h - bh), Size(bw, bh), CornerRadius(4.dp.toPx()),
            )
        }
        goal?.let {
            val y = (h - it / max * h).toFloat()
            drawLine(color, Offset(0f, y), Offset(w, y), 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
        }
    }
    Row(Modifier.fillMaxWidth()) {
        bars.forEach { T(it.first, 9.sp, Muted, modifier = Modifier.weight(1f), align = TextAlign.Center) }
    }
    Row(Modifier.fillMaxWidth()) {
        bars.forEach { T(fmtV(it.second), 9.sp, TextC, modifier = Modifier.weight(1f), align = TextAlign.Center) }
    }
}

fun fmtV(v: Double): String = if (v >= 100) Math.round(v).toString() else String.format("%.1f", v).removeSuffix(".0").removeSuffix(",0")
