package com.example.core

import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class PrayerSchedule(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int
) {
    fun orderedFive(): List<Pair<String, Int>> = listOf(
        "Fajr" to fajrMinutes,
        "Dhuhr" to dhuhrMinutes,
        "Asr" to asrMinutes,
        "Maghrib" to maghribMinutes,
        "Isha" to ishaMinutes
    )
}

data class NextPrayerInfo(
    val name: String,
    val targetTimeFormatted: String,
    val countdownFormatted: String,
    val isTomorrow: Boolean
)

/**
 * 100% offline astronomical prayer time calculator (Karachi/MWL solar equations).
 * Supports Hanafi (shadow factor 2) and Shafi/Standard (shadow factor 1) Asr modes.
 */
object PrayerTimesCalculator {

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(h: Double): Double = h - 24.0 * floor(h / 24.0)

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        val eqt = q / 15.0 - fixHour(ra)
        return decl to eqt
    }

    private fun hourAngleForAltitude(lat: Double, decl: Double, altDeg: Double): Double {
        val num = sin(degToRad(altDeg)) - sin(degToRad(lat)) * sin(degToRad(decl))
        val den = cos(degToRad(lat)) * cos(degToRad(decl))
        val cosVal = (num / den).coerceIn(-1.0, 1.0)
        return radToDeg(acos(cosVal)) / 15.0
    }

    private fun asrFactorOffset(lat: Double, decl: Double, shadowFactor: Double): Double {
        val diff = kotlin.math.abs(lat - decl)
        val angle = radToDeg(atan(1.0 / (shadowFactor + tan(degToRad(diff)))))
        return hourAngleForAltitude(lat, decl, angle)
    }

    fun calculate(
        latitude: Double,
        longitude: Double,
        timezoneOffsetHours: Double,
        isHanafiAsr: Boolean,
        calendar: Calendar = Calendar.getInstance()
    ): PrayerSchedule {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val (decl, eqt) = sunPosition(jd + 0.5)

        val dhuhr = 12.0 + timezoneOffsetHours - longitude / 15.0 - eqt
        val fajrAngle = -18.0
        val ishaAngle = -18.0
        val sunriseAngle = -0.833

        val fajr = dhuhr - hourAngleForAltitude(latitude, decl, fajrAngle)
        val sunrise = dhuhr - hourAngleForAltitude(latitude, decl, sunriseAngle)
        val asr = dhuhr + asrFactorOffset(latitude, decl, if (isHanafiAsr) 2.0 else 1.0)
        val maghrib = dhuhr + hourAngleForAltitude(latitude, decl, sunriseAngle)
        val isha = dhuhr + hourAngleForAltitude(latitude, decl, ishaAngle)

        fun toMin(hours: Double): Int {
            val h = fixHour(hours)
            return kotlin.math.round(h * 60.0).toInt().coerceIn(0, 1439)
        }

        return PrayerSchedule(
            fajrMinutes = toMin(fajr),
            sunriseMinutes = toMin(sunrise),
            dhuhrMinutes = toMin(dhuhr + 0.03),
            asrMinutes = toMin(asr),
            maghribMinutes = toMin(maghrib),
            ishaMinutes = toMin(isha)
        )
    }

    fun formatMinutes12h(minutes: Int): String {
        val safe = ((minutes % 1440) + 1440) % 1440
        val h24 = safe / 60
        val m = safe % 60
        val amPm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
    }

    fun computeNextPrayer(schedule: PrayerSchedule, now: Calendar = Calendar.getInstance()): NextPrayerInfo {
        val nowSeconds = now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)

        val list = schedule.orderedFive()
        for ((name, mins) in list) {
            val targetSec = mins * 60
            if (targetSec > nowSeconds) {
                val diff = targetSec - nowSeconds
                return NextPrayerInfo(
                    name = name,
                    targetTimeFormatted = formatMinutes12h(mins),
                    countdownFormatted = formatCountdown(diff),
                    isTomorrow = false
                )
            }
        }
        // Next is Fajr tomorrow
        val tomorrowFajrSec = schedule.fajrMinutes * 60 + 24 * 3600
        val diff = tomorrowFajrSec - nowSeconds
        return NextPrayerInfo(
            name = "Fajr",
            targetTimeFormatted = formatMinutes12h(schedule.fajrMinutes),
            countdownFormatted = formatCountdown(diff),
            isTomorrow = true
        )
    }

    private fun formatCountdown(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hrs = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    }
}
