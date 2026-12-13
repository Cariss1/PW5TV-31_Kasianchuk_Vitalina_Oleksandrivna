package ua.kpi.biogasmonitor.pw5.screens

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import ua.kpi.biogasmonitor.pw5.receivers.NotificationActionReceiver
import ua.kpi.biogasmonitor.pw5.workers.BiogasNotificationWorker
import java.util.concurrent.TimeUnit
import kotlin.random.Random

@Composable
fun Pz18NotificationsScreen() {
    val context = LocalContext.current
    var level by remember { mutableIntStateOf(2) }
    var lastEventLog by remember { mutableStateOf("Очікування подій моніторингу...") }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(
            "ПЗ №18: Сповіщення біогазової установки",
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
                Text("Базовий рівень: миттєве локальне сповіщення про генерацію газу")
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    sendSimpleBiogasNotification(context)
                    lastEventLog = "Надіслано базове сповіщення про вихід CH₄"
                }) {
                    Text("Надіслати сповіщення про метантенк")
                }
            }
            1 -> {
                Text("Середній рівень: планування через WorkManager та канали категорій")
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    scheduleBiogasNotification(
                        context = context,
                        category = "Температура",
                        message = "Температура термофільного реактора МТ-2: 56.5 °C",
                        delaySeconds = 5
                    )
                    lastEventLog = "Заплановано канал «Температура» через 5 с"
                }) {
                    Text("Нагадування про температуру (5 с)")
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    scheduleBiogasNotification(
                        context = context,
                        category = "Тиск газгольдера",
                        message = "Перевірте запобіжний клапан газгольдера (тиск 3.8 кПа)",
                        delaySeconds = 8
                    )
                    lastEventLog = "Заплановано канал «Тиск газгольдера» через 8 с"
                }) {
                    Text("Нагадування про перевірку клапана (8 с)")
                }
            }
            2 -> {
                Text("Просунутий рівень: інтерактивне сповіщення з кнопками дій")
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    sendInteractiveBiogasNotification(context)
                    lastEventLog = "Надіслано інтерактивне сповіщення (Підтвердити / Відкласти)"
                }) {
                    Text("Надіслати аварійне сповіщення з діями")
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("Журнал статусу сповіщень:", fontWeight = FontWeight.Bold)
                Text(lastEventLog)
            }
        }
    }
}

private fun sendSimpleBiogasNotification(context: Context) {
    val builder = NotificationCompat.Builder(context, "BIOGAS_BASIC")
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Біогазова установка МТ-1")
        .setContentText("Прогноз добового виходу біогазу оновлено: 435 м³/добу")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)

    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
        NotificationManagerCompat.from(context).notify(Random.nextInt(), builder.build())
    }
}

private fun scheduleBiogasNotification(context: Context, category: String, message: String, delaySeconds: Int) {
    val channelId = if (category == "Температура") "BIOGAS_TEMP" else "BIOGAS_PRESSURE"
    val request = OneTimeWorkRequestBuilder<BiogasNotificationWorker>()
        .setInitialDelay(delaySeconds.toLong(), TimeUnit.SECONDS)
        .setInputData(
            workDataOf(
                "title" to "Біогазова установка — $category",
                "message" to message,
                "channel" to channelId
            )
        )
        .build()

    WorkManager.getInstance(context).enqueue(request)
    Toast.makeText(context, "Сповіщення «$category» заплановано на $delaySeconds с", Toast.LENGTH_SHORT).show()
}

private fun sendInteractiveBiogasNotification(context: Context) {
    val notificationId = 2001

    val confirmIntent = Intent(context, NotificationActionReceiver::class.java).apply {
        action = "CONFIRM"
        putExtra("notification_id", notificationId)
    }
    val confirmPending = PendingIntent.getBroadcast(
        context, notificationId + 1, confirmIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
        action = "SNOOZE"
        putExtra("notification_id", notificationId)
    }
    val snoozePending = PendingIntent.getBroadcast(
        context, notificationId + 2, snoozeIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val builder = NotificationCompat.Builder(context, "BIOGAS_ADVANCED")
        .setSmallIcon(android.R.drawable.ic_dialog_alert)
        .setContentTitle("Критичний рівень H₂S у метантенку МТ-2")
        .setContentText("Концентрація сірководню перевищила 180 ppm. Підтвердіть продувку.")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .addAction(android.R.drawable.ic_input_add, "Підтвердити", confirmPending)
        .addAction(android.R.drawable.ic_delete, "Відкласти", snoozePending)

    if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }
}