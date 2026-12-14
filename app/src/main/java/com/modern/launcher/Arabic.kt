package com.modern.launcher

import android.icu.util.Calendar
import android.icu.util.IslamicCalendar

object Ar {
    // Index = DayOfWeek.value - 1 (Monday = 0 ... Sunday = 6)
    val days = listOf("الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت", "الأحد")

    val months = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    val hijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )
}

/** Converts 0-9 to Arabic-Indic digits (٠-٩). */
fun String.ar(): String = buildString {
    for (c in this@ar) {
        append(if (c in '0'..'9') ('٠' + (c - '0')) else c)
    }
}

/** Hijri date (Umm al-Qura) as "٤ رجب ١٤٤٨". */
fun hijriToday(): String {
    val cal = IslamicCalendar()
    cal.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA)
    cal.timeInMillis = System.currentTimeMillis()
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val month = cal.get(Calendar.MONTH)
    val year = cal.get(Calendar.YEAR)
    return "$day ${Ar.hijriMonths[month]} $year".ar()
}
