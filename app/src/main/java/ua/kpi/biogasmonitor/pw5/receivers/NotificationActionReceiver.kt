package ua.kpi.biogasmonitor.pw5.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("notification_id", -1)
        val manager = NotificationManagerCompat.from(context)

        when (intent.action) {
            "CONFIRM" -> {
                Toast.makeText(context, "Тривогу метантенка підтверджено оператором", Toast.LENGTH_SHORT).show()
                if (id != -1) manager.cancel(id)
            }
            "SNOOZE" -> {
                Toast.makeText(context, "Перевірку клапана відкладено на 15 хв", Toast.LENGTH_SHORT).show()
                if (id != -1) manager.cancel(id)
            }
        }
    }
}