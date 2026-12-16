package br.com.joaodestido.lilasclima

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.concurrent.Executors

class WeatherWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        schedule(context)
        updateAll(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) updateAll(context)
    }

    companion object {
        private const val ACTION_REFRESH = "br.com.joaodestido.lilasclima.REFRESH"
        private val executor = Executors.newSingleThreadExecutor()

        fun updateAll(context: Context) {
            val app = context.applicationContext
            executor.execute {
                val prefs = app.getSharedPreferences("weather", Context.MODE_PRIVATE)
                val city = prefs.getString("city", "São Paulo") ?: "São Paulo"
                val lat = prefs.getFloat("lat", -23.5505f).toDouble()
                val lon = prefs.getFloat("lon", -46.6333f).toDouble()
                try {
                    val w = WeatherData.load(lat, lon)
                    render(app, city, w.temperature.toInt().toString() + "°", w.description,
                        "Sensação " + w.feelsLike.toInt() + "°",
                        "Máx. " + w.max.toInt() + "°  •  Mín. " + w.min.toInt() + "°",
                        "Umidade " + w.humidity + "%  •  Vento " + w.wind.toInt() + " km/h")
                } catch (_: Exception) {
                    render(app, city, "--°", "Não foi possível atualizar", "Confira a conexão",
                        "Máx. --°  •  Mín. --°", "Umidade --%  •  Vento -- km/h")
                }
            }
        }

        private fun render(context: Context, city: String, temp: String, condition: String,
                           feels: String, range: String, details: String) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, WeatherWidget::class.java)
            val ids = manager.getAppWidgetIds(component)
            val views = RemoteViews(context.packageName, R.layout.weather_widget).apply {
                setTextViewText(R.id.city, city)
                setTextViewText(R.id.temp, temp)
                setTextViewText(R.id.condition, condition)
                setTextViewText(R.id.feels, feels)
                setTextViewText(R.id.range, range)
                setTextViewText(R.id.details, details)
                val intent = Intent(context, WeatherWidget::class.java).setAction(ACTION_REFRESH)
                val pending = PendingIntent.getBroadcast(context, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                setOnClickPendingIntent(R.id.refresh, pending)
                setOnClickPendingIntent(R.id.temp, pending)
            }
            manager.updateAppWidget(ids, views)
        }

        private fun schedule(context: Context) {
            val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, WeatherWidget::class.java).setAction(ACTION_REFRESH)
            val pending = PendingIntent.getBroadcast(context, 1, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            alarm.setInexactRepeating(AlarmManager.RTC, System.currentTimeMillis() + 60000,
                30 * 60 * 1000L, pending)
        }
    }
}
