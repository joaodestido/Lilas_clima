package br.com.joaodestido.lilasclima

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class WeatherData(
    val temperature: Double, val feelsLike: Double, val humidity: Int, val wind: Double,
    val max: Double, val min: Double, val description: String, val hourly: List<String>
) {
    companion object {
        fun load(lat: Double, lon: Double): WeatherData {
            val address = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m&hourly=temperature_2m,precipitation_probability&daily=temperature_2m_max,temperature_2m_min&forecast_days=1&timezone=auto"
            val root = JSONObject(get(address))
            val current = root.getJSONObject("current")
            val daily = root.getJSONObject("daily")
            val hourlyData = root.getJSONObject("hourly")
            val times = hourlyData.getJSONArray("time")
            val temps = hourlyData.getJSONArray("temperature_2m")
            val rain = hourlyData.getJSONArray("precipitation_probability")
            val rows = ArrayList<String>()
            val now = current.getString("time").take(13)
            var added = 0
            for (i in 0 until times.length()) {
                if (times.getString(i).take(13) >= now && added < 4) {
                    rows.add(times.getString(i).takeLast(5) + " · " + temps.getDouble(i).toInt() +
                        "° · chuva " + rain.getInt(i) + "%")
                    added++
                }
            }
            return WeatherData(current.getDouble("temperature_2m"),
                current.getDouble("apparent_temperature"), current.getInt("relative_humidity_2m"),
                current.getDouble("wind_speed_10m"), daily.getJSONArray("temperature_2m_max").getDouble(0),
                daily.getJSONArray("temperature_2m_min").getDouble(0),
                describe(current.getInt("weather_code")), rows)
        }

        fun geocode(city: String): Pair<Double, Double> {
            val q = URLEncoder.encode(city, "UTF-8")
            val root = JSONObject(get("https://geocoding-api.open-meteo.com/v1/search?name=$q&count=1&language=pt&format=json"))
            val results = root.optJSONArray("results") ?: throw Exception("Cidade não encontrada.")
            if (results.length() == 0) throw Exception("Cidade não encontrada.")
            val item = results.getJSONObject(0)
            return Pair(item.getDouble("latitude"), item.getDouble("longitude"))
        }

        private fun get(address: String): String {
            val connection = URL(address).openConnection() as HttpURLConnection
            connection.connectTimeout = 12000
            connection.readTimeout = 12000
            connection.setRequestProperty("User-Agent", "LilasClima/1.0")
            return try {
                if (connection.responseCode !in 200..299) throw Exception("Falha ao consultar o serviço de clima.")
                connection.inputStream.bufferedReader().use { it.readText() }
            } finally { connection.disconnect() }
        }

        private fun describe(code: Int): String = when (code) {
            0 -> "Céu limpo"
            1, 2 -> "Parcialmente nublado"
            3 -> "Nublado"
            45, 48 -> "Neblina"
            51, 53, 55, 56, 57 -> "Garoa"
            61, 63, 65, 66, 67 -> "Chuva"
            71, 73, 75, 77 -> "Neve"
            80, 81, 82 -> "Pancadas de chuva"
            85, 86 -> "Neve em pancadas"
            95, 96, 99 -> "Trovoadas"
            else -> "Condição variável"
        }
    }
}
