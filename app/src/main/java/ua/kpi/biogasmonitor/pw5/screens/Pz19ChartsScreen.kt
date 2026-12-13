package ua.kpi.biogasmonitor.pw5.screens

import android.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.CombinedChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import kotlin.random.Random

@Composable
fun Pz19ChartsScreen() {
    var level by remember { mutableIntStateOf(2) }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text(
            "ПЗ №19: Аналітика та графіки виробітку біогазу",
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
            0 -> Pz19BasicLineChart()
            1 -> Pz19MediumBarChart()
            2 -> Pz19AdvancedCombinedChart()
        }
    }
}

@Composable
private fun Pz19BasicLineChart() {
    Text("Добова динаміка виходу біогазу (м³/год)", style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(8.dp))
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(320.dp),
        factory = { context ->
            LineChart(context).apply {
                val random = Random(42)
                val entries = (0..23).map { hour ->
                    Entry(hour.toFloat(), 18f + random.nextFloat() * 14f)
                }
                val dataSet = LineDataSet(entries, "Вихід біогазу (м³/год)").apply {
                    color = Color.BLUE
                    lineWidth = 2.5f
                    setDrawCircles(true)
                    setDrawValues(false)
                }
                data = LineData(dataSet)
                description.text = "Години доби"
                setTouchEnabled(true)
                setPinchZoom(true)
                animateX(800)
            }
        }
    )
}

@Composable
private fun Pz19MediumBarChart() {
    var selectedReactor by remember { mutableStateOf<Pair<String, Float>?>(null) }
    val reactors = listOf("МТ-1 Київ", "БГУ-2 Оболонь", "РБ-3 Бортничі", "МТ-4 Бровари", "БГУ-5 Ірпінь")

    Text("Порівняння продуктивності метантенків (м³/добу)", style = MaterialTheme.typography.titleSmall)
    Spacer(Modifier.height(8.dp))

    Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                BarChart(context).apply {
                    val random = Random(123)
                    val entries = reactors.indices.map { i ->
                        BarEntry(i.toFloat(), 350f + random.nextFloat() * 450f)
                    }
                    val dataSet = BarDataSet(entries, "Біогаз (м³/добу)").apply {
                        color = Color.rgb(0, 150, 136)
                        valueTextSize = 11f
                    }
                    xAxis.valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String =
                            reactors.getOrElse(value.toInt()) { "" }
                    }
                    xAxis.granularity = 1f
                    axisRight.isEnabled = false
                    data = BarData(dataSet)
                    description.text = "Об'єкти комплексу"
                    animateY(800)

                    setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                        override fun onValueSelected(e: Entry?, h: Highlight?) {
                            if (e != null) {
                                selectedReactor = reactors.getOrElse(e.x.toInt()) { "" } to e.y
                            }
                        }
                        override fun onNothingSelected() { selectedReactor = null }
                    })
                }
            }
        )
        selectedReactor?.let { (name, yieldValue) ->
            Card(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    "Об'єкт: $name\nВихід: ${"%.1f".format(yieldValue)} м³/добу",
                    modifier = Modifier.padding(8.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun Pz19AdvancedCombinedChart() {
    var interval by remember { mutableStateOf("Години") }
    var selectedPoint by remember { mutableStateOf<Pair<String, Float>?>(null) }
    val intervals = listOf("Години", "Дні", "Тижні")

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        intervals.forEach { item ->
            Button(
                onClick = { interval = item; selectedPoint = null },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (interval == item) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.secondary
                )
            ) { Text(item) }
        }
    }
    Spacer(Modifier.height(8.dp))

    Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                CombinedChart(context).apply {
                    description.text = "Факт + Прогноз CH₄"
                    setTouchEnabled(true)
                    setPinchZoom(true)
                    axisRight.isEnabled = false
                    xAxis.granularity = 1f
                }
            },
            update = { chart ->
                val random = Random(321)
                val labels: List<String>
                val barEntries = mutableListOf<BarEntry>()
                val lineEntries = mutableListOf<Entry>()

                when (interval) {
                    "Години" -> {
                        labels = (0..11).map { "${it * 2}:00" }
                        labels.forEachIndexed { i, _ ->
                            val v = 22f + random.nextFloat() * 15f
                            barEntries.add(BarEntry(i.toFloat(), v))
                            lineEntries.add(Entry(i.toFloat(), v * 1.04f))
                        }
                    }
                    "Дні" -> {
                        labels = (1..7).map { "День $it" }
                        labels.forEachIndexed { i, _ ->
                            val v = 420f + random.nextFloat() * 180f
                            barEntries.add(BarEntry(i.toFloat(), v))
                            lineEntries.add(Entry(i.toFloat(), v * 1.03f))
                        }
                    }
                    else -> {
                        labels = (1..4).map { "Тиж $it" }
                        labels.forEachIndexed { i, _ ->
                            val v = 2900f + random.nextFloat() * 700f
                            barEntries.add(BarEntry(i.toFloat(), v))
                            lineEntries.add(Entry(i.toFloat(), v * 1.05f))
                        }
                    }
                }

                val barSet = BarDataSet(barEntries, "Фактичний вихід (м³)").apply {
                    color = Color.rgb(103, 58, 183)
                    setDrawValues(false)
                }
                val lineSet = LineDataSet(lineEntries, "Прогноз моделі (м³)").apply {
                    color = Color.rgb(255, 87, 34)
                    lineWidth = 2.5f
                    mode = LineDataSet.Mode.CUBIC_BEZIER
                    setDrawValues(false)
                }

                chart.data = CombinedData().apply {
                    setData(BarData(barSet))
                    setData(LineData(lineSet))
                }
                chart.xAxis.valueFormatter = object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String =
                        labels.getOrElse(value.toInt()) { "" }
                }
                chart.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                    override fun onValueSelected(e: Entry?, h: Highlight?) {
                        if (e != null) {
                            selectedPoint = labels.getOrElse(e.x.toInt()) { "" } to e.y
                        }
                    }
                    override fun onNothingSelected() { selectedPoint = null }
                })
                chart.invalidate()
            }
        )

        selectedPoint?.let { (lbl, value) ->
            Card(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    "Інтервал: $lbl\nОбсяг: ${"%.1f".format(value)} м³",
                    modifier = Modifier.padding(8.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}