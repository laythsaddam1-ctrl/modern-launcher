package com.modern.launcher

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val ClockStyleNames = listOf("عمودية", "زجاجية", "عقارب", "حلقة", "بالكلمات", "ملونة", "بدون")

private val HourWords = listOf(
    "الواحدة", "الثانية", "الثالثة", "الرابعة", "الخامسة", "السادسة",
    "السابعة", "الثامنة", "التاسعة", "العاشرة", "الحادية عشرة", "الثانية عشرة"
)

@Composable
fun ClockBlock(styleIndex: Int) {
    if (styleIndex == 6) return
    val context = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay((60 - now.second) * 1000L)
        }
    }

    val is24 = DateFormat.is24HourFormat(context)
    val h12 = (now.hour % 12).let { if (it == 0) 12 else it }
    val hh = (if (is24) now.hour else h12).toString().padStart(2, '0').ar()
    val mm = now.minute.toString().padStart(2, '0').ar()
    val day = Ar.days[now.dayOfWeek.value - 1]
    val gregorian = "${now.dayOfMonth} ${Ar.months[now.monthValue - 1]} ${now.year}".ar()
    val hijri = remember(now.toLocalDate()) { hijriToday() }
    val cs = MaterialTheme.colorScheme
    val on = cs.onBackground
    val full = Modifier.fillMaxWidth()

    when (styleIndex) {
        1 -> Column(
            full.glass(RoundedCornerShape(32.dp)).padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$hh:$mm", fontSize = 64.sp, fontWeight = FontWeight.Thin, color = on)
            Text("$day، $gregorian", fontSize = 15.sp, color = on)
            Text("$hijri هـ", fontSize = 13.sp, color = on)
        }
        2 -> Row(full, verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(140.dp).glass(RoundedCornerShape(50))) {
                Canvas(Modifier.fillMaxSize().padding(12.dp)) {
                    val c = Offset(size.width / 2, size.height / 2)
                    val r = size.minDimension / 2
                    fun end(turn: Float, len: Float): Offset {
                        val a = turn * 2 * PI.toFloat() - PI.toFloat() / 2
                        return Offset(c.x + cos(a) * r * len, c.y + sin(a) * r * len)
                    }
                    for (i in 0 until 12) {
                        drawLine(on.copy(alpha = 0.6f), end(i / 12f, 0.88f), end(i / 12f, 1f), 3f)
                    }
                    drawLine(on, c, end((h12 % 12 + now.minute / 60f) / 12f, 0.52f), 10f, StrokeCap.Round)
                    drawLine(cs.primary, c, end(now.minute / 60f, 0.8f), 6f, StrokeCap.Round)
                    drawCircle(cs.primary, 8f, c)
                }
            }
            Spacer(Modifier.width(18.dp))
            DateColumn(day, gregorian, hijri)
        }
        3 -> Row(full, verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(140.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize().padding(6.dp)) {
                    val w = 10.dp.toPx()
                    drawCircle(on.copy(alpha = 0.18f), style = Stroke(w))
                    drawArc(
                        cs.primary, -90f, now.minute * 6f, false,
                        style = Stroke(w, cap = StrokeCap.Round)
                    )
                }
                Text("$hh:$mm", fontSize = 32.sp, fontWeight = FontWeight.SemiBold, color = on)
            }
            Spacer(Modifier.width(18.dp))
            DateColumn(day, gregorian, hijri)
        }
        4 -> Column(full.padding(horizontal = 8.dp)) {
            Text("الساعة", fontSize = 20.sp, color = on)
            Text(HourWords[h12 - 1], fontSize = 46.sp, fontWeight = FontWeight.Bold, color = cs.primary)
            Text(
                if (now.minute == 0) "تمامًا" else "و ${now.minute.toString().ar()} دقيقة",
                fontSize = 24.sp,
                color = on
            )
            Text("$day، $gregorian", fontSize = 14.sp, color = on)
        }
        5 -> Column(full, horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "$hh:$mm",
                style = TextStyle(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFFF4081))
                    ),
                    fontSize = 80.sp,
                    fontWeight = FontWeight.Black
                )
            )
            Text("$day، $gregorian", fontSize = 15.sp, color = on)
        }
        else -> Row(full.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(hh, fontSize = 68.sp, lineHeight = 62.sp, fontWeight = FontWeight.SemiBold, color = on)
                Text(mm, fontSize = 68.sp, lineHeight = 62.sp, fontWeight = FontWeight.Light, color = cs.primary)
            }
            Spacer(Modifier.width(18.dp))
            Box(Modifier.width(2.dp).height(112.dp).background(on.copy(alpha = 0.2f)))
            Spacer(Modifier.width(18.dp))
            DateColumn(day, gregorian, hijri)
        }
    }
}

@Composable
private fun DateColumn(day: String, gregorian: String, hijri: String) {
    val on = MaterialTheme.colorScheme.onBackground
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(day, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = on)
        Text("$gregorian م", fontSize = 15.sp, color = on)
        Text("$hijri هـ", fontSize = 15.sp, color = on)
    }
}
