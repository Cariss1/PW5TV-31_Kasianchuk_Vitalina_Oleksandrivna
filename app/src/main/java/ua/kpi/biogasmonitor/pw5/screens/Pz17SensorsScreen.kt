package ua.kpi.biogasmonitor.pw5.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.sqrt

@Composable
fun Pz17SensorsScreen() {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val lightSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }

    var level by remember { mutableIntStateOf(2) }
    var accelMagnitude by remember { mutableFloatStateOf(9.81f) }
    var lightLux by remember { mutableFloatStateOf(0f) }
    var threshold by remember { mutableFloatStateOf(12f) }
    var showAccel by remember { mutableStateOf(true) }
    var showLight by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let { ev ->
                    when (ev.sensor.type) {
                        Sensor.TYPE_ACCELEROMETER -> {
                            accelMagnitude = sqrt(
                                ev.values[0] * ev.values[0] +
                                        ev.values[1] * ev.values[1] +
                                        ev.values[2] * ev.values[2]
                            )
                        }
                        Sensor.TYPE_LIGHT -> {
                            lightLux = ev.values[0]
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        lightSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }

        onDispose { sensorManager.unregisterListener(listener) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(
            "ПЗ №17: Моніторинг датчиків біогазової установки",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = level == 0, onClick = { level = 0 }, label = { Text("Базовий") })
            FilterChip(selected = level == 1, onClick = { level = 1 }, label = { Text("Середній") })
            FilterChip(selected = level == 2, onClick = { level = 2 }, label = { Text("Просунутий") })
        }
        Spacer(Modifier.height(10.dp))

        when (level) {
            0 -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Базовий рівень: Датчик вібрації мішалки (Акселерометр)", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Поточна вібрація: ${"%.2f".format(accelMagnitude)} м/с²")
                    }
                }
            }
            1 -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Датчик вібрації мішалки МТ-1", fontWeight = FontWeight.Bold)
                            Text("Прискорення: ${"%.2f".format(accelMagnitude)} м/с²")
                        }
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Оптичний датчик мутності субстрату", fontWeight = FontWeight.Bold)
                            Text("Освітленість: ${"%.2f".format(lightLux)} lx")
                        }
                    }
                }
            }
            2 -> {
                Text("Поріг аварійного сповіщення: ${"%.1f".format(threshold)}")
                Slider(
                    value = threshold,
                    onValueChange = { threshold = it },
                    valueRange = 0f..50f
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = showAccel,
                        onClick = { showAccel = !showAccel },
                        label = { Text("Вібрація (Акселерометр)") }
                    )
                    FilterChip(
                        selected = showLight,
                        onClick = { showLight = !showLight },
                        label = { Text("Мутність (Світло)") }
                    )
                }
                Spacer(Modifier.height(8.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showAccel) {
                        item {
                            val isAlert = accelMagnitude > threshold
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isAlert) MaterialTheme.colorScheme.errorContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Датчик вібрації мішалки МТ-1", fontWeight = FontWeight.Bold)
                                        Text("${"%.2f".format(accelMagnitude)} м/с²")
                                    }
                                    if (isAlert) {
                                        Text("⚠ ПЕРЕВИЩЕННЯ", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    if (showLight) {
                        item {
                            val isAlert = lightLux > threshold
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isAlert) MaterialTheme.colorScheme.errorContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Оптичний датчик біомаси (Light)", fontWeight = FontWeight.Bold)
                                        Text("${"%.2f".format(lightLux)} lx")
                                    }
                                    if (isAlert) {
                                        Text("⚠ ПЕРЕВИЩЕННЯ", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}