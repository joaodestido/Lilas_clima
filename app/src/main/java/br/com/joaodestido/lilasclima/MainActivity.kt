package br.com.joaodestido.lilasclima

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var cityInput: EditText
    private lateinit var status: TextView
    private lateinit var result: TextView
    private lateinit var cityLabel: TextView
    private val prefs by lazy { getSharedPreferences("weather", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(33, 22, 49)
        window.navigationBarColor = Color.rgb(33, 22, 49)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(22))
            setBackgroundColor(Color.rgb(23, 16, 32))
        }
        fun label(value: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        root.addView(label("LILAS CLIMA", 13f, 0xFFD8BFFF.toInt(), true))
        root.addView(label("O tempo, no seu ritmo.", 23f, Color.WHITE, true).apply {
            setPadding(0, dp(6), 0, dp(18))
        })
        cityInput = EditText(this).apply {
            setSingleLine(true); hint = "Digite uma cidade"; setTextColor(Color.WHITE)
            setHintTextColor(0xFFB9A8CC.toInt()); setPadding(dp(14), 0, dp(14), 0)
            setBackgroundColor(0xFF342642.toInt())
        }
        root.addView(cityInput, LinearLayout.LayoutParams(-1, dp(52)))
        root.addView(Button(this).apply {
            text = "BUSCAR CIDADE"
            setOnClickListener { searchCity() }
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(10) })
        cityLabel = label(prefs.getString("city", "São Paulo") ?: "São Paulo", 17f, 0xFFE9DFFF.toInt(), true)
        cityLabel.setPadding(0, dp(24), 0, dp(6))
        root.addView(cityLabel)
        result = label("Consultando o clima...", 15f, Color.WHITE)
        result.setPadding(0, dp(8), 0, dp(12))
        root.addView(result)
        root.addView(Button(this).apply {
            text = "ATUALIZAR CLIMA"
            setOnClickListener { refreshWeather() }
        }, LinearLayout.LayoutParams(-1, dp(50)))
        status = label("Dados meteorológicos via Open-Meteo", 11f, 0xFFB9A8CC.toInt())
        status.gravity = Gravity.CENTER
        root.addView(status, LinearLayout.LayoutParams(-1, dp(42)))
        setContentView(root)
        refreshWeather()
    }

    private fun searchCity() {
        val name = cityInput.text.toString().trim()
        if (name.isEmpty()) { status.text = "Digite o nome de uma cidade."; return }
        status.text = "Procurando cidade..."
        worker.execute {
            try {
                val coords = WeatherData.geocode(name)
                prefs.edit().putString("city", name).putFloat("lat", coords.first.toFloat())
                    .putFloat("lon", coords.second.toFloat()).apply()
                runOnUiThread { cityLabel.text = name; refreshWeather() }
            } catch (e: Exception) {
                runOnUiThread { status.text = e.message ?: "Não foi possível buscar a cidade." }
            }
        }
    }

    private fun refreshWeather() {
        status.text = "Atualizando..."
        worker.execute {
            try {
                val lat = prefs.getFloat("lat", -23.5505f).toDouble()
                val lon = prefs.getFloat("lon", -46.6333f).toDouble()
                val data = WeatherData.load(lat, lon)
                val city = prefs.getString("city", "São Paulo") ?: "São Paulo"
                val report = data.temperature.toInt().toString() + "°  ·  " + data.description +
                    "\nSensação de " + data.feelsLike.toInt() + "°" +
                    "\nMáxima " + data.max.toInt() + "°   Mínima " + data.min.toInt() + "°" +
                    "\n\nUmidade " + data.humidity + "%   ·   Vento " + data.wind.toInt() + " km/h" +
                    "\n\nPRÓXIMAS HORAS\n" + data.hourly.joinToString("\n")
                runOnUiThread {
                    cityLabel.text = city
                    result.text = report
                    status.text = "Atualizado agora"
                }
                WeatherWidget.updateAll(this)
            } catch (e: Exception) {
                runOnUiThread { status.text = e.message ?: "Falha ao atualizar. Verifique sua conexão." }
            }
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
