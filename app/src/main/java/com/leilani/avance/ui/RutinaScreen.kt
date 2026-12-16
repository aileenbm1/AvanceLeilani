package com.leilani.avance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leilani.avance.*
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun RutinaScreen(date: LocalDate, onDate: (LocalDate) -> Unit, openExercise: (String) -> Unit) {
    val data = Store.data
    val day = PlanData.dayFor(date.dayOfWeek)
    val log = Store.day(date)
    val week = Calc.weekStart(date)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        // selector de día de la semana
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("L", "M", "M", "J", "V", "S", "D").forEachIndexed { i, l ->
                val d = week.plusDays(i.toLong())
                val sel = d == date
                val emoji = PlanData.dayFor(d.dayOfWeek)?.emoji ?: "·"
                Column(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(if (sel) Lime.copy(alpha = 0.2f) else CardBg)
                        .clickable { onDate(d) }.padding(horizontal = 9.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    T(l, 12.sp, if (sel) Lime else Muted, bold = sel)
                    T(emoji, 12.sp)
                }
            }
        }

        if (day == null) {
            Header(fmtDay(date), "Descanso total 😌")
            Card { T("Hoy no toca entrenar. Recupera, toma tu agua y respeta tus horarios de comida.", 14.sp) }
            return@Column
        }

        Header(day.subtitle, "${day.emoji} ${day.title}")
        Card {
            T("Claves LMV", 13.sp, bold = true)
            day.keys.forEach { k -> T("• $k", 12.sp, if (k.contains("DROP")) RedC else TextC) }
        }
        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                T("Pre‑entreno Lipocide (20 min antes)", 13.sp, modifier = Modifier.weight(1f))
                Check(log.preDone) { Store.updateDay(date) { it.copy(preDone = !it.preDone, supplements = if (!it.preDone) it.supplements + "pre" else it.supplements - "pre") } }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                T("Electrolitos + 1 L de agua durante pesas", 13.sp, modifier = Modifier.weight(1f))
                Check(log.electrolytesDone) {
                    Store.updateDay(date) {
                        val on = !it.electrolytesDone
                        it.copy(electrolytesDone = on, supplements = if (on) it.supplements + "electro" else it.supplements - "electro",
                            waterMl = if (on) it.waterMl + 1000 else (it.waterMl - 1000).coerceAtLeast(0))
                    }
                }
            }
        }

        day.blocks.forEach { b ->
            Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.Bottom) {
                T(b.title, 15.sp, bold = true)
                T("  ${b.subtitle}", 11.sp, Muted)
            }
            Card(Modifier.padding(top = 0.dp)) {
                b.exercises.forEachIndexed { i, ex ->
                    val sets = log.workout[ex.id]
                    val doneCount = sets?.count { it.done } ?: 0
                    val total = ex.sets.size
                    val prev = Calc.previous(data, ex.id, date)
                    val nowBest = Calc.bestKg(sets)
                    val prevBest = Calc.bestKg(prev)
                    Row(Modifier.fillMaxWidth().clickable { openExercise(ex.id) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Check(doneCount == total) {
                            Store.updateDay(date) { d ->
                                val cur = d.workout[ex.id] ?: List(total) { SetLog() }
                                val allDone = cur.size == total && cur.all { it.done }
                                d.copy(workout = d.workout + (ex.id to List(total) { k -> (cur.getOrNull(k) ?: SetLog()).copy(done = !allDone) }))
                            }
                        }
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            T(ex.name, 14.sp, bold = doneCount in 1 until total)
                            val sub = when {
                                doneCount in 1 until total -> "En curso · $doneCount de $total series"
                                sets != null && sets.any { it.kg.isNotBlank() } -> sets.filter { it.kg.isNotBlank() }.joinToString(" → ") { it.kg } + " kg"
                                prev != null -> "Anterior: " + prev.filter { it.kg.isNotBlank() }.joinToString(" → ") { it.kg } + " kg"
                                else -> ex.sets.joinToString(" · ") { it.target }
                            }
                            T(sub, 11.sp, if (doneCount in 1 until total) Lime else Muted)
                        }
                        if (nowBest != null && prevBest != null) {
                            val diff = nowBest - prevBest
                            when {
                                diff > 0 -> Pill("▲ +${Calc.fmt1(diff)} kg")
                                diff < 0 -> Pill("▼ ${Calc.fmt1(diff)} kg", Yellow)
                                else -> Pill("= igual", Muted)
                            }
                        } else T("›", 18.sp, Muted)
                    }
                    if (i < b.exercises.lastIndex) Divider()
                }
            }
        }

        if (day.cardio) {
            Card {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        T("🚴 Cardio 40 min al final · FC 100–130", 14.sp)
                        T("Caminata inclinada o escalera infinita", 11.sp, Muted)
                    }
                    Check(log.cardioDone) { Store.updateDay(date) { it.copy(cardioDone = !it.cardioDone) } }
                }
            }
        }
    }
}
