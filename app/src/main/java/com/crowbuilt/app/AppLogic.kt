package com.crowbuilt.app

/** منطق أساسي نقي قابل للاختبار الآلي قبل التسليم. */
object AppLogic {
    fun kind(): String = "youtube_downloader"
    fun add(a: Double, b: Double): Double = a + b
    fun divide(a: Double, b: Double): Double =
        if (b == 0.0) Double.NaN else a / b
    fun total(values: List<Double>): Double = values.sum()
    fun matches(query: String, item: String): Boolean =
        query.isBlank() || item.contains(query, ignoreCase = true)
    fun formatClock(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0)
        return "%02d:%02d".format(s / 60, s % 60)
    }
    fun convertKmToMiles(km: Double): Double = km * 0.621371
    fun convertCelsiusToFahrenheit(c: Double): Double = c * 9.0 / 5.0 + 32.0
    fun validYoutubeId(url: String): String? =
        Regex("(?:v=|youtu\\.be/|shorts/|embed/)([A-Za-z0-9_-]{6,})")
            .find(url)?.groupValues?.get(1)
}
