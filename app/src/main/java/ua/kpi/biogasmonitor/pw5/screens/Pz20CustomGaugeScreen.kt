package ua.kpi.biogasmonitor.pw5.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun Pz20CustomGaugeScreen() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val gyroscope = remember { sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) }

    var level by remember { mutableIntStateOf(2) }
    var accelX by remember { mutableFloatStateOf(0f) }
    var accelY by remember { mutableFloatStateOf(0f) }
    var gyroZ by remember { mutableFloatStateOf(0f) }

    // Налаштування користувацького компонента на просунутому рівні
    var scaleFactor by remember { mutableFloatStateOf(1.0f) }
    var accentColor by remember { mutableStateOf(Color(0xFF00897B)) }

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    when (it.sensor.type) {
                        Sensor.TYPE_ACCELEROMETER -> {
                            accelX = it.values[0]
                            accelY = it.values[1]
                        }
                        Sensor.TYPE_GYROSCOPE -> {
                            gyroZ = it.values[2]
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        gyroscope?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }

        onDispose { sensorManager.unregisterListener(listener) }
    }

    val animatedX by animateFloatAsState(targetValue = accelX, label = "animX")
    val animatedY by animateFloatAsState(targetValue = accelY, label = "animY")
    val animatedGyro by animateFloatAsState(targetValue = gyroZ, label = "animGyro")

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(
            "ПЗ №20: Користувацькі індикатори мішалки метантенка",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = level == 0, onClick = { level = 0 }, label = { Text("Базовий") })
            FilterChip(selected = level == 1, onClick = { level = 1 }, label = { Text("Середній") })
            FilterChip(selected = level == 2, onClick = { level = 2 }, label = { Text("Просунутий") })
        }
        Spacer(Modifier.height(12.dp))

        when (level) {
            0 -> {
                Text("Базовий рівень: індикатор відхилення осі мішалки (Акселерометр)")
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0xFFECEFF1)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = (animatedX * 15).dp, y = (-animatedY * 15).dp)
                            .size(48.dp)
                            .background(Color(0xFFD32F2F), shape = CircleShape)
                    )
                }
            }
            1 -> {
                val tiltMagnitude = sqrt(animatedX * animatedX + animatedY * animatedY)
                val smoothTilt by animateFloatAsState(
                    targetValue = tiltMagnitude,
                    animationSpec = tween(150),
                    label = "arcTilt"
                )
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Амплітуда навантаження валу: ${"%.2f".format(smoothTilt)} м/с²",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(24.dp))
                    Canvas(modifier = Modifier.size(200.dp)) {
                        drawArc(
                            color = Color.LightGray.copy(alpha = 0.4f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 24f)
                        )
                        val sweep = (smoothTilt * 24f).coerceIn(0f, 360f)
                        drawArc(
                            color = Color(0xFF2E7D32),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = Stroke(width = 24f, cap = StrokeCap.Round)
                        )
                    }
                }
            }
            2 -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Векторний індикатор: Акселерометр (X, Y) + Гіроскоп (Z)")
                    Text(
                        "X: ${"%.2f".format(animatedX)} | Y: ${"%.2f".format(animatedY)} | Gyro Z: ${"%.2f".format(animatedGyro)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))

                    // Налаштування кольору та масштабу компонента
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { accentColor = Color(0xFF00897B) }) { Text("Смарагд") }
                        Button(onClick = { accentColor = Color(0xFF1565C0) }) { Text("Синій") }
                        Button(onClick = { accentColor = Color(0xFFD84315) }) { Text("Помаранч") }
                    }
                    Text("Масштаб вектора: ${"%.1f".format(scaleFactor)}x")
                    Slider(
                        value = scaleFactor,
                        onValueChange = { scaleFactor = it },
                        valueRange = 0.5f..2.0f
                    )

                    Spacer(Modifier.height(12.dp))
                    BiogasVectorCompassCanvas(
                        accelX = animatedX,
                        accelY = animatedY,
                        gyroZ = animatedGyro,
                        scale = scaleFactor,
                        primaryColor = accentColor
                    )
                }
            }
        }
    }
}

@Composable
fun BiogasVectorCompassCanvas(
    accelX: Float,
    accelY: Float,
    gyroZ: Float,
    scale: Float,
    primaryColor: Color
) {
    Canvas(modifier = Modifier.size(210.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = (size.minDimension / 2.3f) * scale.coerceAtMost(1.15f)

        // Зовнішня шкала реактора
        drawCircle(
            color = primaryColor.copy(alpha = 0.25f),
            radius = radius,
            center = center,
            style = Stroke(width = 6f)
        )

        // Вектор акселерометра (зміщення центру мас)
        drawLine(
            color = primaryColor,
            start = center,
            end = Offset(
                center.x + animatedCoord(accelX, scale),
                center.y - animatedCoord(accelY, scale)
            ),
            strokeWidth = 7f,
            cap = StrokeCap.Round
        )

        // Вектор гіроскопа (кутова швидкість обертання)
        val angle = atan2(gyroZ, 1f)
        drawLine(
            color = Color.Red,
            start = center,
            end = Offset(
                center.x + radius * 0.85f * cos(angle),
                center.y + radius * 0.85f * sin(angle)
            ),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
    }
}

private fun animatedCoord(value: Float, scale: Float): Float = (value * 10f * scale).coerceIn(-95f, 95f)