package com.leilani.avance.ui

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leilani.avance.*
import kotlinx.coroutines.delay
import java.time.LocalDate

@Composable
fun ExerciseScreen(date: LocalDate, exId: String, onBack: () -> Unit, onNext: (String) -> Unit) {
    val ex = PlanData.exercise(exId) ?: run { onBack(); return }
    val day = PlanData.dayFor(date.dayOfWeek)
    val restSec = day?.restSec ?: 90
    val list = day?.exercises ?: listOf(ex)
    val idx = list.indexOfFirst { it.id == exId }
    val log = Store.day(date)
    val sets = log.workout[exId] ?: List(ex.sets.size) { SetLog() }
    val prev = Calc.previous(Store.data, exId, date)
    val ctx = LocalContext.current

    var restLeft by remember { mutableIntStateOf(0) }
    var restTotal by remember { mutableIntStateOf(restSec) }
    LaunchedEffect(restLeft > 0) {
        while (restLeft > 0) {
            delay(1000)
            restLeft--
            if (restLeft == 0) vibrate(ctx)
        }
    }

    fun saveSet(i: Int, f: (SetLog) -> SetLog) = Store.updateDay(date) { d ->
        val cur = (d.workout[exId] ?: List(ex.sets.size) { SetLog() }).toMutableList()
        while (cur.size < ex.sets.size) cur.add(SetLog())
        cur[i] = f(cur[i])
        d.copy(workout = d.workout + (exId to cur.toList()))
    }

    val current = sets.indexOfFirst { !it.done }.let { if (it == -1) ex.sets.lastIndex else it }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        T("‹ Rutina · Ejercicio ${idx + 1} de ${list.size}", 14.sp, Muted, modifier = Modifier.padding(top = 8.dp).clickable { onBack() })
        T(ex.name, 22.sp, bold = true)
        Card(borderColor = Lime.copy(alpha = 0.35f)) {
            T("💡 TIP LMV: ${ex.tip}", 12.sp)
            ex.note?.let { T("⚠️ $it", 12.sp, Yellow, modifier = Modifier.padding(top = 4.dp)) }
        }

        Card {
            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                T("Serie", 11.sp, Muted, modifier = Modifier.weight(1.2f))
                T("Meta", 11.sp, Muted, modifier = Modifier.weight(0.9f), align = TextAlign.Center)
                T("Anterior", 11.sp, Muted, modifier = Modifier.weight(1f), align = TextAlign.Center)
                T(if (ex.timeBased) "Seg" else "Kg", 11.sp, Muted, modifier = Modifier.weight(1.1f), align = TextAlign.Center)
                T("Reps", 11.sp, Muted, modifier = Modifier.weight(1.1f), align = TextAlign.Center)
                Spacer(Modifier.width(34.dp))
            }
            ex.sets.forEachIndexed { i, st ->
                val s = sets.getOrNull(i) ?: SetLog()
                val p = prev?.getOrNull(i)
                Row(
                    Modifier.fillMaxWidth().then(if (i == current && !s.done) Modifier.background(Lime.copy(alpha = 0.07f)) else Modifier).padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    T((if (st.drop) "↳ " else "") + st.label, 12.sp, if (st.drop) RedC else TextC, bold = true, modifier = Modifier.weight(1.2f))
                    T(st.target, 12.sp, modifier = Modifier.weight(0.9f), align = TextAlign.Center)
                    T(if (p != null && p.kg.isNotBlank()) "${p.kg}×${p.reps}" else "–", 12.sp, Muted, modifier = Modifier.weight(1f), align = TextAlign.Center)
                    CellField(s.kg, { v -> saveSet(i) { it.copy(kg = v) } }, Modifier.weight(1.1f).padding(horizontal = 2.dp), placeholder = p?.kg ?: "")
                    CellField(s.reps, { v -> saveSet(i) { it.copy(reps = v) } }, Modifier.weight(1.1f).padding(horizontal = 2.dp), placeholder = p?.reps ?: "")
                    Box(Modifier.width(34.dp), contentAlignment = Alignment.Center) {
                        Check(s.done) {
                            val nowDone = !s.done
                            saveSet(i) { it.copy(done = nowDone, kg = it.kg.ifBlank { p?.kg ?: "" }, reps = it.reps.ifBlank { p?.reps ?: "" }) }
                            // el drop set va sin descanso
                            val next = ex.sets.getOrNull(i + 1)
                            if (nowDone && next != null && !next.drop) { restTotal = restSec; restLeft = restSec }
                        }
                    }
                }
            }
        }

        Card(Modifier) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                T(if (restLeft > 0) "Descanso" else "Descanso · ${restSec} s", 13.sp, Muted)
                T(String.format("%d:%02d", restLeft / 60, restLeft % 60), 44.sp, if (restLeft > 0) TextC else Muted, bold = true)
                Bar(if (restTotal > 0) 1f - restLeft.toFloat() / restTotal else 0f, Lime, 6.dp)
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlineBtn("−15 s", Muted, Modifier.weight(1f)) { restLeft = (restLeft - 15).coerceAtLeast(0) }
                    OutlineBtn(if (restLeft > 0) "Saltar" else "Iniciar", Lime, Modifier.weight(1f)) {
                        if (restLeft > 0) restLeft = 0 else { restTotal = restSec; restLeft = restSec }
                    }
                    OutlineBtn("+15 s", Muted, Modifier.weight(1f)) { restLeft += 15; if (restLeft > restTotal) restTotal = restLeft }
                }
            }
        }

        Card {
            val s = sets.getOrNull(current) ?: SetLog()
            Scale("Sensación (serie ${current + 1})", s.feel, listOf("😣", "😐", "💪", "🔥")) { v -> saveSet(current) { it.copy(feel = v) } }
        }

        val next = list.getOrNull(idx + 1)
        if (next != null) MainBtn("Siguiente: ${next.name} ›") { onNext(next.id) }
        else MainBtn("✓ Terminar rutina") { onBack() }
    }
}

private fun vibrate(ctx: Context) {
    try {
        @Suppress("DEPRECATION")
        val v = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        v?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), -1))
    } catch (_: Exception) {}
}
