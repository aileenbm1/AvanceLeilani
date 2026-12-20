package com.leilani.avance.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leilani.avance.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

val es: Locale = Locale("es", "MX")
fun fmtDay(d: LocalDate): String =
    d.format(DateTimeFormatter.ofPattern("EEEE d MMM", es)).replaceFirstChar { it.uppercase() }

@Composable
fun HoyScreen(date: LocalDate, onDate: (LocalDate) -> Unit, openShop: () -> Unit, openMeal: (String) -> Unit) {
    val data = Store.data
    val plan = data.plan
    val log = Store.day(date)
    val m = Calc.dayMacros(plan, log)
    val t = plan.targets
    val meals = Calc.mealsFor(plan, date)
    val sups = Calc.supplementsFor(plan, date)
    val waterGoal = Calc.waterGoal(data)
    val today = LocalDate.now()
    val streak = Calc.streak(data, today)
    var showExtra by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            T("‹", 26.sp, Lime, modifier = Modifier.clickable { onDate(date.minusDays(1)) }.padding(end = 10.dp))
            Column(Modifier.weight(1f)) {
                T(fmtDay(date) + " · " + plan.name.replace("Plan de alimentación ", "Plan "), 13.sp, Muted)
                T(if (date == today) "Hoy" else if (date == today.minusDays(1)) "Ayer" else fmtDay(date), 22.sp, bold = true)
            }
            if (date != today) T("Hoy ›", 14.sp, Lime, modifier = Modifier.clickable { onDate(today) }.padding(8.dp))
            else Pill("🔥 Racha $streak días")
            if (date < today) T("›", 26.sp, Lime, modifier = Modifier.clickable { onDate(date.plusDays(1)) }.padding(start = 6.dp))
        }

        if (log.dayType != "normal") {
            Card(borderColor = if (log.dayType == "refeed") Lime else RedC) {
                T(if (log.dayType == "refeed") "⚡ Día de Refeed" else "🍕 Comida libre", 15.sp, if (log.dayType == "refeed") Lime else RedC, bold = true)
                if (log.dayNote.isNotBlank()) T(log.dayNote, 12.sp, Muted)
            }
        }

        // ---- Anillo + macros ----
        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(110.dp), contentAlignment = Alignment.Center) {
                    val frac = (m.kcal / t.kcal).toFloat().coerceIn(0f, 1f)
                    val over = m.kcal > t.kcal * 1.05
                    Canvas(Modifier.fillMaxSize().padding(6.dp)) {
                        val sw = 11.dp.toPx()
                        val s = Size(size.width - sw, size.height - sw)
                        val o = Offset(sw / 2, sw / 2)
                        drawArc(Track, 0f, 360f, false, o, s, style = Stroke(sw))
                        drawArc(if (over) RedC else Lime, -90f, 360f * frac, false, o, s, style = Stroke(sw, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        T(String.format(es, "%,d", m.kcal.toInt()), 21.sp, bold = true)
                        T("de ${String.format(es, "%,d", t.kcal)} kcal", 11.sp, Muted)
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    MacroRow("Proteína", m.p, t.p, Blue)
                    MacroRow("Carbohidratos", m.c, t.c, Yellow)
                    MacroRow("Grasas", m.f, t.f, Pink)
                }
            }
        }

        // ---- Comidas ----
        Card {
            Row { T("Comidas del plan", 14.sp, bold = true, modifier = Modifier.weight(1f)); T("${Calc.mealsDone(plan, date, log)} de ${meals.size}", 11.sp, Muted) }
            meals.forEachIndexed { i, slot ->
                val ml = log.meals[slot.id]
                val opt = slot.options.getOrNull(ml?.option ?: 0) ?: slot.options.first()
                val mm = Calc.optionMacros(opt, ml)
                Row(Modifier.fillMaxWidth().clickable { openMeal(slot.id) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Check(ml?.done == true) {
                        Store.updateDay(date) { d ->
                            val cur = d.meals[slot.id] ?: MealLog()
                            d.copy(meals = d.meals + (slot.id to cur.copy(done = !cur.done)))
                        }
                    }
                    T(slot.time, 11.sp, Muted, modifier = Modifier.width(56.dp).padding(start = 10.dp))
                    Column(Modifier.weight(1f)) {
                        T(slot.name + if (slot.options.size > 1) " · " + opt.name.substringBefore(" ·") else "", 14.sp)
                        T(opt.items.filter { it.kcal > 0 }.joinToString(", ") { it.name.substringBefore(" (") }, 11.sp, Muted)
                    }
                    T("${Calc.fmt(mm.kcal)} kcal", 11.sp, Muted)
                }
                if (i < meals.lastIndex) Divider()
            }
            if (log.extras.isNotEmpty()) {
                Divider()
                log.extras.forEachIndexed { i, e ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        T("➕ ${e.name}", 13.sp, modifier = Modifier.weight(1f))
                        T("${Calc.fmt(e.kcal)} kcal · P${Calc.fmt(e.p)}", 11.sp, Muted)
                        T("  ✕", 13.sp, RedC, modifier = Modifier.clickable {
                            Store.updateDay(date) { d -> d.copy(extras = d.extras.filterIndexed { j, _ -> j != i }) }
                        })
                    }
                }
            }
            T("➕ Agregar algo fuera del plan", 13.sp, Lime, modifier = Modifier.padding(top = 6.dp).clickable { showExtra = true })
        }
        OutlineBtn("🛒 Lista del súper", Lime, Modifier.fillMaxWidth().padding(top = 10.dp)) { openShop() }

        // ---- Agua + suplementos ----
        Card {
            Row { T("💧 Agua", 14.sp, bold = true, modifier = Modifier.weight(1f)); T("meta ${Calc.fmt1(waterGoal / 1000.0)} L", 11.sp, Muted) }
            Row(verticalAlignment = Alignment.Bottom) {
                T(Calc.fmt1(log.waterMl / 1000.0), 22.sp, bold = true)
                T(" / ${Calc.fmt1(waterGoal / 1000.0)} L", 13.sp, Muted)
            }
            Spacer(Modifier.height(4.dp))
            Bar(log.waterMl.toFloat() / waterGoal, Blue)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(250, 500, 1000).forEach { ml ->
                    OutlineBtn(if (ml < 1000) "+$ml ml" else "+1 L", Blue, Modifier.weight(1f)) {
                        Store.updateDay(date) { it.copy(waterMl = it.waterMl + ml) }
                    }
                }
                OutlineBtn("−250", Muted, Modifier.weight(0.8f)) { Store.updateDay(date) { it.copy(waterMl = (it.waterMl - 250).coerceAtLeast(0)) } }
            }
        }
        Card {
            Row { T("💊 Suplementos", 14.sp, bold = true, modifier = Modifier.weight(1f)); T("${sups.count { it.id in log.supplements }} / ${sups.size}", 11.sp, Muted) }
            sups.forEach { s ->
                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Check(s.id in log.supplements) {
                        Store.updateDay(date) { d -> d.copy(supplements = if (s.id in d.supplements) d.supplements - s.id else d.supplements + s.id) }
                    }
                    Column(Modifier.padding(start = 10.dp)) {
                        T("${s.name} · ${s.dose}", 13.sp)
                        T(s.moment, 11.sp, Muted)
                    }
                }
            }
        }

        // ---- Cómo me siento ----
        Card {
            T("Cómo te sientes", 14.sp, bold = true)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                T("😴 Sueño", 13.sp, modifier = Modifier.weight(1f))
                T("−", 22.sp, Lime, modifier = Modifier.clickable { Store.updateDay(date) { it.copy(sleepH = (it.sleepH - 0.5).coerceAtLeast(0.0)) } }.padding(horizontal = 12.dp))
                T("${Calc.fmt1(log.sleepH)} h", 15.sp, bold = true)
                T("+", 22.sp, Lime, modifier = Modifier.clickable { Store.updateDay(date) { it.copy(sleepH = if (it.sleepH == 0.0) 7.0 else it.sleepH + 0.5) } }.padding(horizontal = 12.dp))
            }
            Scale("⚡ Energía", log.energy, listOf("1", "2", "3", "4", "5")) { v -> Store.updateDay(date) { it.copy(energy = v) } }
            Scale("🙂 Ánimo", log.mood, listOf("😣", "😕", "😐", "🙂", "😄")) { v -> Store.updateDay(date) { it.copy(mood = v) } }
        }

        // ---- Tipo de día ----
        Card {
            T("¿Hoy fue un día especial?", 14.sp, bold = true)
            val refeedsMonth = data.days.filter { it.key.startsWith(date.toString().substring(0, 7)) && it.value.dayType == "refeed" }.size
            T("Refeeds este mes: $refeedsMonth de ${t.refeedsPerMonth}", 11.sp, Muted)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlineBtn("⚡ Refeed", Lime, Modifier.weight(1f), filled = log.dayType == "refeed") {
                    Store.updateDay(date) { it.copy(dayType = if (it.dayType == "refeed") "normal" else "refeed") }
                }
                OutlineBtn("🍕 Comida libre", RedC, Modifier.weight(1f), filled = log.dayType == "libre") {
                    Store.updateDay(date) { it.copy(dayType = if (it.dayType == "libre") "normal" else "libre") }
                }
            }
            if (log.dayType != "normal") {
                var note by remember(date) { mutableStateOf(log.dayNote) }
                OutlinedTextField(
                    note, { note = it; Store.updateDay(date) { d -> d.copy(dayNote = it) } },
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    placeholder = { Text("¿Qué comiste? ej. Tacos de carne asada", fontSize = 13.sp) },
                )
            }
        }
    }

    if (showExtra) ExtraDialog(onDismiss = { showExtra = false }) { e ->
        Store.updateDay(date) { it.copy(extras = it.extras + e) }
        showExtra = false
    }
}

@Composable
private fun MacroRow(name: String, v: Double, target: Int, color: androidx.compose.ui.graphics.Color) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        T(name, 12.sp, modifier = Modifier.weight(1f))
        T("${Calc.fmt(v)} / $target g", 12.sp, if (v > target * 1.1) RedC else TextC, bold = true)
    }
    Spacer(Modifier.height(3.dp))
    Bar((v / target).toFloat(), color)
}

@Composable
fun Scale(label: String, value: Int, labels: List<String>, onPick: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        T(label, 13.sp, modifier = Modifier.weight(1f))
        labels.forEachIndexed { i, l ->
            val v = i + 1
            Box(
                Modifier.padding(start = 4.dp).size(34.dp)
                    .then(if (value == v) Modifier.background(Lime.copy(alpha = 0.25f), androidx.compose.foundation.shape.RoundedCornerShape(8.dp)) else Modifier)
                    .clickable { onPick(if (value == v) 0 else v) },
                contentAlignment = Alignment.Center,
            ) { T(l, 15.sp, if (value == v) Lime else TextC, align = TextAlign.Center) }
        }
    }
}

@Composable
fun ExtraDialog(onDismiss: () -> Unit, onSave: (Extra) -> Unit) {
    var name by remember { mutableStateOf("") }
    var kcal by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    var c by remember { mutableStateOf("") }
    var f by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar alimento") },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("¿Qué comiste?") }, singleLine = true)
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumField(kcal, { kcal = it }, Modifier.weight(1f), label = "kcal")
                    NumField(p, { p = it }, Modifier.weight(1f), label = "Prot")
                }
                Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumField(c, { c = it }, Modifier.weight(1f), label = "Carbs")
                    NumField(f, { f = it }, Modifier.weight(1f), label = "Grasa")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) onSave(Extra(name.trim(), kcal.toD() ?: 0.0, p.toD() ?: 0.0, c.toD() ?: 0.0, f.toD() ?: 0.0))
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
