package com.leilani.avance.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leilani.avance.*
import java.time.LocalDate

@Composable
fun MealScreen(date: LocalDate, slotId: String, onBack: () -> Unit) {
    val plan = Store.data.plan
    val slot = plan.meals.firstOrNull { it.id == slotId } ?: run { onBack(); return }
    val log = Store.day(date)
    val ml = log.meals[slotId] ?: MealLog()
    val optIdx = ml.option.coerceIn(0, slot.options.lastIndex)
    val opt = slot.options[optIdx]
    val mm = Calc.optionMacros(opt, ml)
    var editing by remember { mutableStateOf(false) }

    fun save(f: (MealLog) -> MealLog) = Store.updateDay(date) { d -> d.copy(meals = d.meals + (slotId to f(d.meals[slotId] ?: MealLog()))) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        T("‹ Hoy", 14.sp, Muted, modifier = Modifier.padding(top = 8.dp).clickable { onBack() })
        T(slot.name + if (slot.time.contains(":")) " · ${slot.time}" else " · 5–10 min después de entrenar", 22.sp, bold = true)

        if (slot.options.size > 1) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                slot.options.forEachIndexed { i, o ->
                    OutlineBtn(o.name, Lime, Modifier.weight(1f), filled = i == optIdx) { save { it.copy(option = i, grams = emptyMap()) } }
                }
            }
        }

        Card {
            Row { T("Ingrediente", 12.sp, Muted, modifier = Modifier.weight(1f)); T("Cantidad", 12.sp, Muted) }
            opt.items.forEachIndexed { i, item ->
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        T(item.name, 14.sp)
                        if (item.kcal > 0) {
                            val im = Calc.itemMacros(item, ml.grams[i])
                            T("${Calc.fmt(im.kcal)} kcal · P${Calc.fmt(im.p)} C${Calc.fmt(im.c)} G${Calc.fmt(im.f)}", 11.sp, Muted)
                        }
                    }
                    if (editing && item.grams != null) {
                        var txt by remember(optIdx, i) { mutableStateOf(Calc.fmt1(ml.grams[i] ?: item.grams)) }
                        CellField(txt, { v ->
                            txt = v
                            val g = v.toD()
                            save { cur -> cur.copy(grams = if (g == null) cur.grams - i else cur.grams + (i to g)) }
                        }, Modifier.width(80.dp), placeholder = "g")
                    } else {
                        val g = ml.grams[i]
                        T(if (g != null) "${Calc.fmt1(g)} g" else item.qty, 13.sp, if (g != null) Yellow else TextC, align = TextAlign.End,
                            modifier = Modifier.widthIn(max = 150.dp))
                    }
                }
                if (i < opt.items.lastIndex) Divider()
            }
        }

        Card {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                Stat(Calc.fmt(mm.kcal), "kcal", TextC)
                Stat("${Calc.fmt(mm.p)} g", "Proteína", Blue)
                Stat("${Calc.fmt(mm.c)} g", "Carbos", Yellow)
                Stat("${Calc.fmt(mm.f)} g", "Grasas", Pink)
            }
        }

        Card {
            T("¿Comiste algo distinto?", 14.sp, bold = true)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlineBtn(if (editing) "Listo" else "✏️ Ajustar gramos", Muted, Modifier.weight(1f)) { editing = !editing }
                OutlineBtn("↺ Como el plan", Muted, Modifier.weight(1f)) { save { it.copy(grams = emptyMap()) }; editing = false }
            }
            T("Para algo fuera del plan usa “Agregar algo fuera del plan” en Hoy.", 11.sp, Muted, modifier = Modifier.padding(top = 6.dp))
        }

        Card { T("📝 Las porciones de carne se pesan en crudo. Cocina con aceite de coco, aguacate o canola.", 12.sp, Muted) }

        MainBtn(if (ml.done) "✓ Cumplida (tocar para desmarcar)" else "✓ Marcar ${slot.name.lowercase()} como cumplida") {
            save { it.copy(done = !it.done, option = optIdx) }
            if (!ml.done) onBack()
        }
    }
}

@Composable
fun Stat(value: String, label: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        T(value, 18.sp, color, bold = true)
        T(label, 11.sp, Muted)
    }
}
