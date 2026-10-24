package com.vitalis.mobile.ui.sessions

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.vitalis.model.ClinicalEvent
import com.vitalis.model.ClinicalEventType
import com.vitalis.model.Measurement
import java.time.Instant

@Composable
fun BpmChart(
    measurements: List<Measurement>,
    events: List<ClinicalEvent>,
    modifier: Modifier = Modifier,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val doseColor = Color(0xFFB26A00)
    val gridColor = Color(0x22000000)

    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        if (measurements.size < 2) return@Canvas

        val values = measurements.map { it.bpm }
        val minValue = (values.min() - 5).coerceAtLeast(0.0)
        val maxValue = values.max() + 5
        val range = (maxValue - minValue).coerceAtLeast(1.0)

        val times = measurements.map { Instant.parse(it.recordedAt).toEpochMilli().toDouble() }
        val startTime = times.first()
        val totalTime = (times.last() - startTime).coerceAtLeast(1.0)

        fun xOf(time: Double) = ((time - startTime) / totalTime * size.width).toFloat()
        fun yOf(bpm: Double) = (size.height - ((bpm - minValue) / range * size.height)).toFloat()

        for (i in 0..3) {
            val y = size.height * i / 3f
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }

        val path = Path()
        measurements.forEachIndexed { index, m ->
            val x = xOf(times[index])
            val y = yOf(m.bpm)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color = lineColor, style = Stroke(width = 3f))

        events.filter { it.type == ClinicalEventType.DOSE }.forEach { event ->
            val x = xOf(Instant.parse(event.timestamp).toEpochMilli().toDouble())
            drawLine(
                color = doseColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)),
            )
        }
    }
}
