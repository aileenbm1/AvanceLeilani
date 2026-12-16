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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leilani.avance.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun SemanaScreen(openDay: (LocalDate) -> Unit) {
    var monthMode by remember { mutableStateOf(false) }
    var anchor by remember { mutableStateOf(LocalDate.now()) }
    val data = Store.data
    val plan = data.plan
    val today = LocalDate.now()

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            T("‹", 26.sp, Lime, modifier = Modifier.clickable { anchor = if (monthMode) anchor.minusMonths(1) else anchor.minusWeeks(1) }.padding(end = 10.dp))
            Column(Modifier.weight(1f)) {
                T(anchor.format(DateTimeFormatter.ofPattern("MMMM yyyy", es)).replaceFirstChar { it.uppercase() }, 13.sp, Muted)
                T(if (monthMode) "Mi mes" else "Mi semana", 22.sp, bold = true)
            }
            Pill("Semana", if (!monthMode) Lime else Muted) { monthMode = false }
            Spacer(Modifier.width(6.dp))
            Pill("Mes", if (monthMode) Lime else Muted) { monthMode = true }
            T("›", 26.sp, Lime, modifier = Modifier.clickable { anchor = if (monthMode) anchor.plusMonths(1) else anchor.plusWeeks(1) }.padding(start = 10.dp))
        }

        val days: List<LocalDate> = if (monthMode) {
            val ym = YearMonth.from(anchor)
            (1..ym.lengthOfMonth()).map { ym.atDay(it) }
        } else {
            val ws = Calc.weekStart(anchor)
            (0..6).map { ws.plusDays(it.toLong()) }
        }

        if (!monthMode) WeekGrid(days, data, today, openDay) else MonthGrid(days, data, today, openDay)

        // Refeeds y comidas libres del mes
        val ym = anchor.toString().substring(0, 7)
        val monthDays = data.days.filter { it.key.startsWith(ym) }.toSortedMap()
        val refeeds = monthDays.filter { it.value.dayType == "refeed" }
        val libres = monthDays.filter { it.value.dayType == "libre" }
        Card {
            Row { T("⚡ Refeeds del mes", 14.sp, bold = true, modifier = Modifier.weight(1f)); T("${refeeds.size} / ${plan.targets.refeedsPerMonth}", 15.sp, Lime, bold = true) }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(plan.targets.refeedsPerMonth) { i ->
                    Box(Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(5.dp)).background(if (i < refeeds.size) Lime else Track))
                }
            }
            if (refeeds.isEmpty()) T("Aún no usas refeeds este mes.", 11.sp, Muted, modifier = Modifier.padding(top = 6.dp))
            refeeds.forEach { (k, v) -> T("${LocalDate.parse(k).dayOfMonth} · ${v.dayNote.ifBlank { "Refeed" }}", 11.sp, Muted, modifier = Modifier.padding(top = 4.dp)) }
            if (refeeds.size > plan.targets.refeedsPerMonth) T("Te pasaste del número de refeeds del mes.", 11.sp, RedC)
        }
        Card {
            Row { T("🍕 Comidas libres", 14.sp, bold = true, modifier = Modifier.weight(1f)); T("${libres.size} este mes", 14.sp, RedC, bold = true) }
            libres.forEach { (k, v) -> T("${LocalDate.parse(k).dayOfMonth} · ${v.dayNote.ifBlank { "Comida libre" }}", 11.sp, Muted, modifier = Modifier.padding(top = 4.dp)) }
        }

        // Resumen
        val logged = days.filter { it <= today }.mapNotNull { d -> data.days[d.toString()]?.let { d to it } }.filter { Calc.hasData(it.second) }
        Card {
            T(if (monthMode) "Resumen del mes" else "Resumen semanal", 14.sp, bold = true)
            if (logged.isEmpty()) {
                T("Todavía no hay registros en este periodo.", 12.sp, Muted, modifier = Modifier.padding(top = 6.dp))
            } else {
                val planned = logged.sumOf { Calc.mealsFor(plan, it.first).size }
                val done = logged.sumOf { Calc.mealsDone(plan, it.first, it.second) }
                val macros = logged.map { Calc.dayMacros(plan, it.second) }
                val trainDays = days.filter { it <= today && PlanData.isTraining(it.dayOfWeek) }
                val trained = trainDays.count { Calc.workoutDone(PlanData.dayFor(it.dayOfWeek), data.days[it.toString()]) }
                val sleeps = logged.map { it.second.sleepH }.filter { it > 0 }
                val energies = logged.map { it.second.energy }.filter { it > 0 }
                SumRow("Cumplimiento de comidas", "${if (planned > 0) done * 100 / planned else 0}%", Lime)
                SumRow("Proteína promedio", "${Calc.fmt(macros.map { it.p }.average())} g / ${plan.targets.p}")
                SumRow("Calorías promedio", "${Calc.fmt(macros.map { it.kcal }.average())} kcal")
                SumRow("Entrenos", "$trained / ${trainDays.size} a la fecha")
                SumRow("Agua promedio", "${Calc.fmt1(logged.map { it.second.waterMl }.average() / 1000)} L")
                if (sleeps.isNotEmpty()) SumRow("Sueño promedio", "${Calc.fmt1(Math.round(sleeps.average() * 10) / 10.0)} h")
                if (energies.isNotEmpty()) SumRow("Energía promedio", "${Calc.fmt1(Math.round(energies.average() * 10) / 10.0)} / 5")
            }
        }
    }
}

@Composable
private fun SumRow(label: String, value: String, color: Color = TextC) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) { T(label, 13.sp, modifier = Modifier.weight(1f)); T(value, 13.sp, color, bold = true) }
}

@Composable
private fun WeekGrid(days: List<LocalDate>, data: AppData, today: LocalDate, openDay: (LocalDate) -> Unit) {
    val plan = data.plan
    Card {
        Row(Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(1.6f))
            listOf("L", "M", "M", "J", "V", "S", "D").forEachIndexed { i, l ->
                T(l, 12.sp, if (days[i] == today) Lime else Muted, bold = days[i] == today, modifier = Modifier.weight(1f).clickable { openDay(days[i]) }, align = TextAlign.Center)
            }
        }
        GridRow("Entreno", days) { d ->
            val td = PlanData.dayFor(d.dayOfWeek)
            val log = data.days[d.toString()]
            when {
                td == null -> "—" to Muted
                d > today -> td.emoji to Muted
                Calc.workoutDone(td, log) -> td.emoji to TextC
                else -> "○" to Muted
            }
        }
        GridRow("Comidas", days) { d ->
            val log = data.days[d.toString()]
            if (d > today || !Calc.hasData(log)) "·" to Muted
            else {
                val done = Calc.mealsDone(plan, d, log!!)
                val tot = Calc.mealsFor(plan, d).size
                "$done/$tot" to (if (done == tot) Lime else if (done >= tot - 1) Yellow else RedC)
            }
        }
        GridRow("Prote", days) { d ->
            val log = data.days[d.toString()]
            if (d > today || !Calc.hasData(log)) "·" to Muted
            else if (Calc.proteinOk(plan, log!!)) "✓" to Lime else "✗" to RedC
        }
        GridRow("Agua", days) { d ->
            val log = data.days[d.toString()]
            val goal = Calc.waterGoal(data)
            if (d > today || !Calc.hasData(log)) "·" to Muted
            else if (log!!.waterMl >= goal) "✓" to Lime else if (log!!.waterMl >= goal / 2) "½" to Yellow else "✗" to RedC
        }
        GridRow("Supl.", days) { d ->
            val log = data.days[d.toString()]
            if (d > today || !Calc.hasData(log)) "·" to Muted
            else {
                val s = Calc.supplementsFor(plan, d)
                val n = s.count { it.id in log!!.supplements }
                "$n/${s.size}" to (if (n == s.size) Lime else Yellow)
            }
        }
        GridRow("Extra", days) { d ->
            when (data.days[d.toString()]?.dayType) {
                "refeed" -> "⚡" to Lime
                "libre" -> "🍕" to RedC
                else -> "" to Muted
            }
        }
        T("🔵🔴 Tren sup. · 🟢🟠 Cuád/Fem · 🟣 Glúteo · ⚡ Refeed · 🍕 Libre · toca un día para abrirlo", 10.sp, Muted, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun GridRow(label: String, days: List<LocalDate>, cell: (LocalDate) -> Pair<String, Color>) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        T(label, 11.sp, Muted, modifier = Modifier.weight(1.6f))
        days.forEach { d ->
            val (txt, c) = cell(d)
            T(txt, 12.sp, c, modifier = Modifier.weight(1f), align = TextAlign.Center)
        }
    }
}

@Composable
private fun MonthGrid(days: List<LocalDate>, data: AppData, today: LocalDate, openDay: (LocalDate) -> Unit) {
    val plan = data.plan
    Card {
        Row(Modifier.fillMaxWidth()) {
            listOf("L", "M", "M", "J", "V", "S", "D").forEach { T(it, 12.sp, Muted, modifier = Modifier.weight(1f), align = TextAlign.Center) }
        }
        val lead = days.first().dayOfWeek.value - 1
        val cells: List<LocalDate?> = List(lead) { null } + days
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                for (i in 0 until 7) {
                    val d = week.getOrNull(i)
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                        if (d != null) {
                            val log = data.days[d.toString()]
                            val lg = log ?: DayLog()
                            val color = when {
                                d > today || !Calc.hasData(log) -> Track
                                lg.dayType == "refeed" -> Lime.copy(alpha = 0.55f)
                                lg.dayType == "libre" -> RedC.copy(alpha = 0.6f)
                                Calc.allMealsDone(plan, d, lg) && Calc.proteinOk(plan, lg) -> Lime
                                Calc.mealsDone(plan, d, lg) >= Calc.mealsFor(plan, d).size - 1 -> Yellow
                                else -> RedC.copy(alpha = 0.35f)
                            }
                            Box(
                                Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)).background(color).clickable { openDay(d) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    T("${d.dayOfMonth}", 12.sp, if (color == Track) TextC else Color.Black, bold = d == today)
                                    val trained = Calc.workoutDone(PlanData.dayFor(d.dayOfWeek), log)
                                    if (trained) T("🏋", 9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        T("Verde: plan y proteína cumplidos · Amarillo: faltó 1 comida · Rojo: faltaron más · 🏋 entrenaste", 10.sp, Muted, modifier = Modifier.padding(top = 6.dp))
    }
}
