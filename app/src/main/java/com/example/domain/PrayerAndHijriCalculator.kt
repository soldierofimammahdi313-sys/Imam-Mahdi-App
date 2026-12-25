package com.example.domain

import com.example.data.CityPreset
import com.example.data.FiqhPrayerRule
import com.example.data.SacredIslamicDate
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class PrayerEntry(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val nameUr: String,
    val time: LocalTime,
    val formattedTime: String
)

data class PrayerSchedule(
    val prayers: List<PrayerEntry>,
    val activePrayerId: String,
    val nextPrayer: PrayerEntry,
    val countdownText: String,
    val qiblaBearingDegrees: Int,
    val intervalProgressFraction: Float = 0.5f
)

data class HijriDateInfo(
    val day: Int,
    val monthNumber: Int,
    val monthNameEn: String,
    val monthNameAr: String,
    val year: Int
) {
    fun formatDisplay(): String = "$day $monthNameEn $year AH"
    fun formatArabic(): String = "$day $monthNameAr $year هـ"
}

data class ZakahKhumsCalculation(
    val netWealth: Double,
    val nisabThreshold: Double,
    val isZakahDue: Boolean,
    val zakahAmount: Double,
    val annualSurplus: Double,
    val khumsAmount: Double
)

object PrayerAndHijriCalculator {

    val CITY_PRESETS = listOf(
        CityPreset("Makkah al-Mukarramah", "Saudi Arabia", 21.4225, 39.8262, 3.0),
        CityPreset("Madinah al-Munawwarah", "Saudi Arabia", 24.4672, 39.6112, 3.0),
        CityPreset("Al-Quds (Jerusalem)", "Palestine", 31.7781, 35.2354, 2.0),
        CityPreset("Najaf al-Ashraf", "Iraq", 32.0000, 44.3360, 3.0),
        CityPreset("Karbala al-Muqaddasa", "Iraq", 32.6160, 44.0249, 3.0),
        CityPreset("Baghdad", "Iraq", 33.3152, 44.3661, 3.0),
        CityPreset("Islamabad", "Pakistan", 33.6844, 73.0479, 5.0),
        CityPreset("Lahore", "Pakistan", 31.5204, 74.3587, 5.0),
        CityPreset("Karachi", "Pakistan", 24.8607, 67.0011, 5.0),
        CityPreset("Qum", "Iran", 34.6416, 50.8746, 3.5),
        CityPreset("Mashhad", "Iran", 36.2605, 59.6168, 3.5),
        CityPreset("Istanbul", "Türkiye", 41.0082, 28.9784, 3.0),
        CityPreset("Cairo", "Egypt", 30.0444, 31.2357, 2.0),
        CityPreset("Riyadh", "Saudi Arabia", 24.7136, 46.6753, 3.0),
        CityPreset("Dubai", "UAE", 25.2048, 55.2708, 4.0),
        CityPreset("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, 8.0),
        CityPreset("Jakarta", "Indonesia", -6.2088, 106.8456, 7.0),
        CityPreset("Dhaka", "Bangladesh", 23.8103, 90.4125, 6.0),
        CityPreset("London", "United Kingdom", 51.5074, -0.1278, 0.0),
        CityPreset("Toronto", "Canada", 43.6532, -79.3832, -5.0),
        CityPreset("New York", "United States", 40.7128, -74.0060, -5.0)
    )

    private val HIJRI_MONTHS_EN = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val HIJRI_MONTHS_AR = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الثاني",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun calculateHijriDate(gregorianDate: LocalDate, offsetDays: Int): HijriDateInfo {
        val adjusted = gregorianDate.plusDays(offsetDays.toLong())
        val jd = gregorianToJulianDay(adjusted.year, adjusted.monthValue, adjusted.dayOfMonth)
        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0).toInt()) * (floor((50 * l2) / 17719.0).toInt()) +
                (floor(l2 / 5670.0).toInt()) * (floor((43 * l2) / 15238.0).toInt())
        val l3 = l2 - (floor((30 - j) / 15.0).toInt()) * (floor((17719 * j) / 50.0).toInt()) -
                (floor(j / 16.0).toInt()) * (floor((15238 * j) / 43.0).toInt()) + 29
        val month = floor((24 * l3) / 709.0).toInt().coerceIn(1, 12)
        val day = (l3 - floor((709 * month) / 24.0).toInt()).coerceIn(1, 30)
        val year = 30 * n + j - 30

        return HijriDateInfo(
            day = day,
            monthNumber = month,
            monthNameEn = HIJRI_MONTHS_EN[month - 1],
            monthNameAr = HIJRI_MONTHS_AR[month - 1],
            year = year
        )
    }

    fun getLunarIlluminationFraction(hijriDay: Int): Float {
        val d = hijriDay.coerceIn(1, 30)
        val angle = (d / 29.53) * Math.PI * 2.0
        return ((1.0 - cos(angle)) / 2.0).toFloat().coerceIn(0.03f, 1.0f)
    }

    fun getLunarPhaseLabel(hijriDay: Int): String = when (hijriDay) {
        1, 2 -> "New Crescent (Hilal)"
        in 3..6 -> "Waxing Crescent"
        in 7..9 -> "First Quarter"
        in 10..13 -> "Waxing Gibbous"
        14, 15 -> "Full Moon (Badr)"
        in 16..20 -> "Waning Gibbous"
        in 21..23 -> "Third Quarter"
        else -> "Waning Crescent"
    }

    fun getUpcomingSacredDates(hijri: HijriDateInfo): List<SacredIslamicDate> {
        val milestones = listOf(
            Triple(1, 10, "Day of Ashura" to ("يوم عاشوراء" to "Martyrdom of Imam al-Husayn (a.s.) at Karbala & fasting of 10 Muharram.")),
            Triple(3, 12, "Mawlid al-Nabi ﷺ" to ("المولد النبوي الشريف" to "Birth of the Final Messenger of Allah, Mercy to the Worlds.")),
            Triple(7, 27, "Al-Isra' wal-Mi'raj" to ("الإسراء والمعراج" to "The Night Journey & Ascension; gift of the five daily prayers.")),
            Triple(8, 15, "Mid-Sha'ban (Shab-e-Barat)" to ("ليلة النصف من شعبان" to "Blessed night of mercy & birth of Imam al-Mahdi (a.t.f.s.).")),
            Triple(9, 1, "1st of Ramadan" to ("بداية شهر رمضان" to "Opening of the blessed month of fasting and revelation of the Qur'an.")),
            Triple(9, 27, "Laylat al-Qadr Search" to ("ليلة القدر" to "Night of Power, better than a thousand months (Qur'an 97:3).")),
            Triple(10, 1, "Eid al-Fitr" to ("عيد الفطر المبارك" to "Festival of gratitude and charity (Zakat al-Fitr) completing Ramadan.")),
            Triple(12, 9, "Day of Arafah" to ("يوم عرفة" to "Supreme day of Hajj standing on the Plain of Arafah and supplication.")),
            Triple(12, 10, "Eid al-Adha" to ("عيد الأضحى المبارك" to "Festival of Sacrifice commemorating Prophet Ibrahim & Isma'il (a.s.).")),
            Triple(12, 18, "Eid al-Ghadir" to ("عيد الغدير الأغر" to "Historic sermon at Ghadir Khumm & Hadith al-Thaqalayn.")),
        )
        val currentTotalDays = (hijri.monthNumber - 1) * 30 + hijri.day
        return milestones.map { (m, d, info) ->
            val targetDays = (m - 1) * 30 + d
            val delta = if (targetDays >= currentTotalDays) targetDays - currentTotalDays else (354 - currentTotalDays + targetDays)
            SacredIslamicDate(
                title = info.first,
                arabicTitle = info.second.first,
                hijriMonth = m,
                hijriDay = d,
                significance = info.second.second,
                daysUntil = delta
            )
        }.sortedBy { it.daysUntil }
    }

    fun calculateZakahAndKhums(
        cashAndSavings: Double,
        goldGrams: Double,
        silverGrams: Double,
        goldPricePerGram: Double,
        silverPricePerGram: Double,
        debtsAndLiabilities: Double,
        annualSurplus: Double,
        useSilverNisab: Boolean
    ): ZakahKhumsCalculation {
        val goldValue = goldGrams.coerceAtLeast(0.0) * goldPricePerGram.coerceAtLeast(0.0)
        val silverValue = silverGrams.coerceAtLeast(0.0) * silverPricePerGram.coerceAtLeast(0.0)
        val netWealth = (cashAndSavings.coerceAtLeast(0.0) + goldValue + silverValue - debtsAndLiabilities.coerceAtLeast(0.0))
            .coerceAtLeast(0.0)
        val goldNisab = 87.48 * goldPricePerGram.coerceAtLeast(0.0)
        val silverNisab = 612.36 * silverPricePerGram.coerceAtLeast(0.0)
        val nisab = if (useSilverNisab) silverNisab else goldNisab
        val zakahDue = netWealth >= nisab && nisab > 0.0
        val zakah = if (zakahDue) netWealth * 0.025 else 0.0
        val khums = annualSurplus.coerceAtLeast(0.0) * 0.20
        return ZakahKhumsCalculation(
            netWealth = netWealth,
            nisabThreshold = nisab,
            isZakahDue = zakahDue,
            zakahAmount = zakah,
            annualSurplus = annualSurplus.coerceAtLeast(0.0),
            khumsAmount = khums
        )
    }

    private fun gregorianToJulianDay(year: Int, month: Int, day: Int): Int {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + (a / 4)
        return floor(365.25 * (y + 4716)).toInt() +
                floor(30.6001 * (m + 1)).toInt() + day + b - 1524
    }

    fun calculateQiblaBearing(latDeg: Double, lngDeg: Double): Int {
        val kaabaLat = Math.toRadians(21.4225)
        val kaabaLng = Math.toRadians(39.8262)
        val phi = Math.toRadians(latDeg)
        val deltaLng = kaabaLng - Math.toRadians(lngDeg)
        val y = sin(deltaLng) * cos(kaabaLat)
        val x = cos(phi) * sin(kaabaLat) - sin(phi) * cos(kaabaLat) * cos(deltaLng)
        val bearing = (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
        return bearing.roundToInt() % 360
    }

    fun calculatePrayerSchedule(
        city: CityPreset,
        fiqhRule: FiqhPrayerRule,
        nowUtc: ZonedDateTime = ZonedDateTime.now(ZoneOffset.UTC)
    ): PrayerSchedule {
        val zoneOffset = ZoneOffset.ofTotalSeconds((city.timeZoneOffsetHours * 3600).roundToInt())
        val cityNow = nowUtc.withZoneSameInstant(zoneOffset)
        val date = cityNow.toLocalDate()

        val jd = gregorianToJulianDay(date.year, date.monthValue, date.dayOfMonth) - 0.5 - city.longitude / 360.0
        val d = jd - 2451545.0
        val g = Math.toRadians((357.529 + 0.98560028 * d) % 360.0)
        val q = (280.459 + 0.98564736 * d) % 360.0
        val l = Math.toRadians((q + 1.915 * sin(g) + 0.020 * sin(2 * g)) % 360.0)
        val e = Math.toRadians(23.439 - 0.00000036 * d)
        val ra = Math.toDegrees(atan2(cos(e) * sin(l), cos(l))) / 15.0
        val raNorm = ((ra % 24.0) + 24.0) % 24.0
        val eqTime = q / 15.0 - raNorm
        val decl = asin(sin(e) * sin(l))

        val noonHours = 12.0 + city.timeZoneOffsetHours - city.longitude / 15.0 - eqTime
        val latRad = Math.toRadians(city.latitude)

        fun sunAngleTimeOffset(angleDeg: Double): Double {
            val top = -sin(Math.toRadians(angleDeg)) - sin(latRad) * sin(decl)
            val bottom = cos(latRad) * cos(decl)
            val cosH = (top / bottom).coerceIn(-0.999, 0.999)
            return Math.toDegrees(acos(cosH)) / 15.0
        }

        fun asrTimeOffset(shadowFactor: Int): Double {
            val angleRad = atan2(1.0, shadowFactor + tan(kotlin.math.abs(latRad - decl)))
            val top = sin(angleRad) - sin(latRad) * sin(decl)
            val bottom = cos(latRad) * cos(decl)
            val cosH = (top / bottom).coerceIn(-0.999, 0.999)
            return Math.toDegrees(acos(cosH)) / 15.0
        }

        val fajrAngle = when (fiqhRule) {
            FiqhPrayerRule.HANAFI -> 18.0
            FiqhPrayerRule.JAFARI -> 16.0
            FiqhPrayerRule.SHAFII_MALIKI_HANBALI -> 18.5
        }
        val asrFactor = if (fiqhRule == FiqhPrayerRule.HANAFI) 2 else 1

        val fajrHours = noonHours - sunAngleTimeOffset(fajrAngle)
        val sunriseHours = noonHours - sunAngleTimeOffset(0.833)
        val dhuhrHours = noonHours + (2.0 / 60.0)
        val asrHours = noonHours + asrTimeOffset(asrFactor)
        val sunsetHours = noonHours + sunAngleTimeOffset(0.833)
        val maghribHours = when (fiqhRule) {
            FiqhPrayerRule.JAFARI -> noonHours + sunAngleTimeOffset(4.0)
            else -> sunsetHours + (2.0 / 60.0)
        }
        val ishaHours = when (fiqhRule) {
            FiqhPrayerRule.HANAFI -> noonHours + sunAngleTimeOffset(18.0)
            FiqhPrayerRule.JAFARI -> noonHours + sunAngleTimeOffset(14.0)
            FiqhPrayerRule.SHAFII_MALIKI_HANBALI -> maghribHours + 1.5
        }

        val list = listOf(
            createPrayerEntry("fajr", "Fajr", "الفجر", "فجر", fajrHours),
            createPrayerEntry("sunrise", "Sunrise", "الشروق", "طلوع آفتاب", sunriseHours),
            createPrayerEntry("dhuhr", "Dhuhr", "الظهر", "ظہر", dhuhrHours),
            createPrayerEntry("asr", "Asr", "العصر", "عصر", asrHours),
            createPrayerEntry("maghrib", "Maghrib", "المغرب", "مغرب", maghribHours),
            createPrayerEntry("isha", "Isha", "العشاء", "عشاء", ishaHours)
        )

        val currentTime = cityNow.toLocalTime()
        val currentMinutes = currentTime.hour * 60 + currentTime.minute
        var activeId = "isha"
        var prevEntry = list.last()
        var nextEntry = list.first()
        var minutesUntilNext = (nextEntry.time.hour * 60 + nextEntry.time.minute) + 24 * 60 - currentMinutes

        for (i in list.indices) {
            val p = list[i]
            val pMin = p.time.hour * 60 + p.time.minute
            if (pMin > currentMinutes) {
                nextEntry = p
                prevEntry = if (i == 0) list.last() else list[i - 1]
                activeId = prevEntry.id
                minutesUntilNext = pMin - currentMinutes
                break
            }
        }

        val prevMins = prevEntry.time.hour * 60 + prevEntry.time.minute
        val nextMins = nextEntry.time.hour * 60 + nextEntry.time.minute
        val totalWindowMins = ((nextMins - prevMins + 24 * 60) % (24 * 60)).coerceAtLeast(1)
        val elapsedMins = ((currentMinutes - prevMins + 24 * 60) % (24 * 60)).coerceIn(0, totalWindowMins)
        val progressFraction = (elapsedMins.toFloat() / totalWindowMins.toFloat()).coerceIn(0.03f, 1f)

        val secsRemaining = (60 - currentTime.second) % 60
        val adjustedMins = if (secsRemaining > 0 && minutesUntilNext > 0) minutesUntilNext - 1 else minutesUntilNext
        val hrs = adjustedMins / 60
        val mins = adjustedMins % 60
        val countdown = String.format(java.util.Locale.US, "%02dh %02dm %02ds", hrs, mins, secsRemaining)

        return PrayerSchedule(
            prayers = list,
            activePrayerId = activeId,
            nextPrayer = nextEntry,
            countdownText = countdown,
            qiblaBearingDegrees = calculateQiblaBearing(city.latitude, city.longitude),
            intervalProgressFraction = progressFraction
        )
    }

    private fun createPrayerEntry(
        id: String,
        nameEn: String,
        nameAr: String,
        nameUr: String,
        decimalHours: Double
    ): PrayerEntry {
        val norm = ((decimalHours % 24.0) + 24.0) % 24.0
        val h = floor(norm).toInt()
        val m = floor((norm - h) * 60.0).toInt().coerceIn(0, 59)
        val time = LocalTime.of(h, m)
        val hour12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        val amPm = if (h >= 12) "PM" else "AM"
        val formatted = String.format(java.util.Locale.US, "%d:%02d %s", hour12, m, amPm)
        return PrayerEntry(id, nameEn, nameAr, nameUr, time, formatted)
    }
}
