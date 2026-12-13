package ua.kpi.biogasmonitor.pw5

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import ua.kpi.biogasmonitor.pw5.screens.*
import ua.kpi.biogasmonitor.pw5.ui.theme.BiogasMonitorApp_PW5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermission()
        createNotificationChannels()

        setContent {
            BiogasMonitorApp_PW5Theme {
                var selectedTab by remember { mutableIntStateOf(0) }
                val tabs = listOf("ПЗ №17", "ПЗ №18", "ПЗ №19", "ПЗ №20")

                Scaffold(
                    topBar = {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            TabRow(selectedTabIndex = selectedTab) {
                                tabs.forEachIndexed { index, title ->
                                    Tab(
                                        selected = selectedTab == index,
                                        onClick = { selectedTab = index },
                                        text = { Text(title, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            0 -> Pz17SensorsScreen()
                            1 -> Pz18NotificationsScreen()
                            2 -> Pz19ChartsScreen()
                            3 -> Pz20CustomGaugeScreen()
                        }
                    }
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channels = listOf(
                NotificationChannel("BIOGAS_BASIC", "Базові сповіщення БГУ", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel("BIOGAS_TEMP", "Температура метантенків", NotificationManager.IMPORTANCE_HIGH),
                NotificationChannel("BIOGAS_PRESSURE", "Тиск газгольдера", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel("BIOGAS_ADVANCED", "Аварійні інтерактивні сповіщення", NotificationManager.IMPORTANCE_HIGH)
            )
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }
}