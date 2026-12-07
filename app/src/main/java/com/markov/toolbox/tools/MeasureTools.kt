package com.markov.toolbox.tools

import android.content.Context
import android.graphics.Paint
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.markov.toolbox.ui.ToolScaffold
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Ruler
// ---------------------------------------------------------------------------

@Composable
fun RulerScreen(onBack: () -> Unit) {
    var scale by remember { mutableStateOf(1f) }
    val colors = MaterialTheme.colorScheme
    val ink = colors.onSurface
    val accent = colors.primary
    val rule = colors.outline

    ToolScaffold(title = "Ruler", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Centimetres on top, inches below. Physical scale is approximate - fine-tune it below.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                val pxPerCm = (160f / 2.54f) * scale * density
                val lineY = size.height * 0.5f
                val labelPaint = Paint().apply {
                    color = ink.toArgb()
                    textSize = 10.dp.toPx()
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                }
                drawLine(rule, Offset(0f, lineY), Offset(size.width, lineY), strokeWidth = 2.dp.toPx())

                // centimetres: ticks up
                var mm = 0
                while (mm * pxPerCm / 10f <= size.width) {
                    val x = mm * pxPerCm / 10f
                    val isCm = mm % 10 == 0
                    val tick = if (isCm) 16.dp.toPx() else 7.dp.toPx()
                    drawLine(
                        color = if (isCm) accent else rule,
                        start = Offset(x, lineY),
                        end = Offset(x, lineY - tick),
                        strokeWidth = (if (isCm) 2.dp else 1.dp).toPx()
                    )
                    if (isCm) {
                        drawContext.canvas.nativeCanvas.drawText(
                            "${mm / 10}",
                            x,
                            lineY - tick - 4.dp.toPx(),
                            labelPaint
                        )
                    }
                    mm++
                }

                // inches: ticks down
                val pxPerInch = pxPerCm * 2.54f
                var eighth = 0
                while (eighth * pxPerInch / 8f <= size.width) {
                    val x = eighth * pxPerInch / 8f
                    val isInch = eighth % 8 == 0
                    val tick = if (isInch) 16.dp.toPx() else if (eighth % 4 == 0) 10.dp.toPx() else 6.dp.toPx()
                    drawLine(
                        color = if (isInch) accent else rule,
                        start = Offset(x, lineY),
                        end = Offset(x, lineY + tick),
                        strokeWidth = (if (isInch) 2.dp else 1.dp).toPx()
                    )
                    if (isInch) {
                        drawContext.canvas.nativeCanvas.drawText(
                            "${eighth / 8}",
                            x,
                            lineY + tick + 14.dp.toPx(),
                            labelPaint
                        )
                    }
                    eighth++
                }
            }
            Text("Calibration", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
            Slider(value = scale, onValueChange = { scale = it }, valueRange = 0.85f..1.15f)
        }
    }
}

// ---------------------------------------------------------------------------
// Protractor
// ---------------------------------------------------------------------------

@Composable
fun ProtractorScreen(onBack: () -> Unit) {
    var angle by remember { mutableStateOf(90f) }
    val colors = MaterialTheme.colorScheme
    val ink = colors.onSurface
    val accent = colors.primary
    val rule = colors.outline

    ToolScaffold(title = "Protractor", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "${angle.toInt()}°",
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Text(
                text = "Drag on the arc to set an angle.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            val cx = w / 2f
                            val cy = h * 0.86f
                            val dx = change.position.x - cx
                            val dy = cy - change.position.y
                            val deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                            angle = deg.coerceIn(0f, 180f)
                        }
                    }
            ) {
                val cx = size.width / 2f
                val cy = size.height * 0.86f
                val r = minOf(size.width / 2f, cy) * 0.82f
                val labelPaint = Paint().apply {
                    color = ink.toArgb()
                    textSize = 9.dp.toPx()
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                }

                drawArc(
                    color = rule,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 2.dp.toPx())
                )

                for (d in 0..180 step 5) {
                    val rad = Math.toRadians(-d.toDouble())
                    val inner = if (d % 30 == 0) r - 14.dp.toPx() else r - 7.dp.toPx()
                    drawLine(
                        color = if (d % 30 == 0) accent else rule,
                        start = Offset(cx + cos(rad).toFloat() * inner, cy + sin(rad).toFloat() * inner),
                        end = Offset(cx + cos(rad).toFloat() * r, cy + sin(rad).toFloat() * r),
                        strokeWidth = 1.dp.toPx()
                    )
                    if (d % 30 == 0) {
                        val lr = r - 26.dp.toPx()
                        drawContext.canvas.nativeCanvas.drawText(
                            "$d",
                            cx + cos(rad).toFloat() * lr,
                            cy + sin(rad).toFloat() * lr + 3.dp.toPx(),
                            labelPaint
                        )
                    }
                }

                val armRad = Math.toRadians(-angle.toDouble())
                drawLine(
                    color = accent,
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(armRad).toFloat() * r, cy + sin(armRad).toFloat() * r),
                    strokeWidth = 3.dp.toPx()
                )
                drawCircle(accent, radius = 6.dp.toPx(), center = Offset(cx, cy))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Level
// ---------------------------------------------------------------------------

@Composable
fun LevelScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var ax by remember { mutableStateOf(0f) }
    var ay by remember { mutableStateOf(0f) }
    var az by remember { mutableStateOf(9.8f) }

    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                ax = event.values[0]
                ay = event.values[1]
                az = event.values[2]
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensor != null) manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }

    val colors = MaterialTheme.colorScheme
    val tilt = Math.toDegrees(atan2(hypot(ax.toDouble(), ay.toDouble()), az.toDouble())).toFloat()
    val level = abs(tilt) < 1.0f

    ToolScaffold(title = "Level", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "${tilt.toInt()}°",
                style = MaterialTheme.typography.headlineMedium,
                color = if (level) colors.primary else colors.onSurface
            )
            Text(
                text = if (level) "Level" else "Tilt the phone until the bubble centres.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = minOf(size.width, size.height) / 2f - 24.dp.toPx()
                drawCircle(colors.outline, radius = radius, center = center, style = Stroke(2.dp.toPx()))
                drawCircle(colors.outline.copy(alpha = 0.4f), radius = radius * 0.42f, center = center, style = Stroke(1.dp.toPx()))

                val dx = (-ax / 9.8f).coerceIn(-1f, 1f)
                val dy = (-ay / 9.8f).coerceIn(-1f, 1f)
                val bubble = Offset(
                    center.x + dx * radius * 0.72f,
                    center.y + dy * radius * 0.72f
                )
                drawCircle(
                    color = if (level) colors.primary else colors.onSurface,
                    radius = radius * 0.16f,
                    center = bubble
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Compass
// ---------------------------------------------------------------------------

@Composable
fun CompassScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var azimuth by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetometer = manager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var haveGravity = false
        var haveMag = false
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> { System.arraycopy(event.values, 0, gravity, 0, 3); haveGravity = true }
                    Sensor.TYPE_MAGNETIC_FIELD -> { System.arraycopy(event.values, 0, geomagnetic, 0, 3); haveMag = true }
                }
                if (haveGravity && haveMag) {
                    val rotation = FloatArray(9)
                    val inclination = FloatArray(9)
                    if (SensorManager.getRotationMatrix(rotation, inclination, gravity, geomagnetic)) {
                        val orientation = FloatArray(3)
                        SensorManager.getOrientation(rotation, orientation)
                        var degrees = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        if (degrees < 0f) degrees += 360f
                        azimuth = degrees
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accelerometer?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        magnetometer?.let { manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { manager.unregisterListener(listener) }
    }

    val colors = MaterialTheme.colorScheme
    val directions = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
    val cardinal = directions[(((azimuth + 22.5f) / 45f).toInt() % 8 + 8) % 8]

    ToolScaffold(title = "Compass", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "${azimuth.toInt()}° $cardinal",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurface
            )
            Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = minOf(size.width, size.height) / 2f - 24.dp.toPx()
                drawCircle(colors.outline, radius = radius, center = center, style = Stroke(2.dp.toPx()))
                for (d in 0 until 360 step 30) {
                    val rad = Math.toRadians((d - 90).toDouble())
                    val inner = radius - if (d % 90 == 0) 16.dp.toPx() else 8.dp.toPx()
                    drawLine(
                        color = colors.outline,
                        start = Offset(center.x + cos(rad).toFloat() * inner, center.y + sin(rad).toFloat() * inner),
                        end = Offset(center.x + cos(rad).toFloat() * radius, center.y + sin(rad).toFloat() * radius),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                val northRad = Math.toRadians((-azimuth - 90).toDouble())
                drawLine(
                    color = colors.primary,
                    start = center,
                    end = Offset(center.x + cos(northRad).toFloat() * radius * 0.82f, center.y + sin(northRad).toFloat() * radius * 0.82f),
                    strokeWidth = 5.dp.toPx()
                )
                drawLine(
                    color = colors.onSurfaceVariant,
                    start = center,
                    end = Offset(center.x, center.y - radius * 0.82f),
                    strokeWidth = 2.dp.toPx()
                )
                drawCircle(colors.primary, radius = 6.dp.toPx(), center = center)
            }
        }
    }
}