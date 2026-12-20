package com.leilani.avance.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leilani.avance.*

private val catColors = mapOf(
    "Proteínas" to Lime, "Lácteos" to Blue, "Carbohidratos" to Yellow, "Frutas" to Pink,
    "Verduras" to Lime, "Despensa" to Muted, "Suplementos" to Blue,
)

@Composable
fun ShopScreen(onBack: () -> Unit, openOptions: () -> Unit) {
    val shop = Store.data.shop
    val plan = Shopping.resolve(shop)
    val cats = Shopping.build(plan)
    val all = cats.flatMap { it.items }
    val done = all.count { it.id in shop.checked }

    fun setShop(f: (ShopState) -> ShopState) = Store.update { it.copy(shop = f(it.shop)) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        T("‹ Volver", 14.sp, Muted, modifier = Modifier.padding(top = 8.dp).clickable { onBack() })
        Row(verticalAlignment = Alignment.CenterVertically) {
            T("🛒 Lista del súper", 22.sp, bold = true, modifier = Modifier.weight(1f))
            Pill("$done / ${all.size}")
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(7 to "Semana", 15 to "Quincena", 30 to "Mes").forEach { (d, l) ->
                Pill(l, if (shop.period == d) Lime else Muted) {
                    // al cambiar el periodo las elecciones vuelven a su reparto por defecto
                    setShop { ShopState(period = d, checked = it.checked) }
                }
            }
            Spacer(Modifier.weight(1f))
            Pill("↺ Nueva lista", Muted) { setShop { it.copy(checked = emptySet()) } }
        }
        T(
            "${plan.days} días · ${plan.training} de entreno · Cena: ${plan.sandwich} sándwich / ${plan.arrachera} arrachera",
            12.sp, Muted, modifier = Modifier.padding(top = 6.dp),
        )
        T("🔁 Cambiar opciones de comida ›", 13.sp, Lime, bold = true, modifier = Modifier.padding(vertical = 6.dp).clickable { openOptions() })
        Bar(if (all.isEmpty()) 0f else done.toFloat() / all.size, Lime)

        cats.forEach { cat ->
            val color = catColors[cat.title] ?: Lime
            Card {
                Row {
                    T("${cat.emoji} ${cat.title.uppercase()}", 13.sp, color, bold = true, modifier = Modifier.weight(1f))
                    T("${cat.items.count { it.id in shop.checked }} de ${cat.items.size}", 11.sp, Muted)
                }
                cat.items.forEachIndexed { i, item ->
                    val checked = item.id in shop.checked
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            setShop { it.copy(checked = if (checked) it.checked - item.id else it.checked + item.id) }
                        }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Check(checked) { setShop { it.copy(checked = if (checked) it.checked - item.id else it.checked + item.id) } }
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(
                                item.name, fontSize = 14.sp, color = if (checked) Color(0xFF777777) else TextC,
                                textDecoration = if (checked) TextDecoration.LineThrough else null,
                            )
                            val note = item.note + if (item.swap) " · 🔁" else ""
                            if (note.isNotBlank()) T(note.trimStart(' ', '·'), 11.sp, Muted)
                        }
                        T(item.qty, 13.sp, if (checked) Muted else TextC, align = TextAlign.End, modifier = Modifier.widthIn(max = 130.dp))
                    }
                    if (i < cat.items.lastIndex) Divider()
                }
            }
        }
        T("Cantidades calculadas con tu plan. Las carnes se pesan en crudo; el arroz o la pasta de tu plan son 120 g ya cocidos.", 11.sp, Muted, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
fun ShopOptionsScreen(onBack: () -> Unit) {
    val shop = Store.data.shop
    val p = Shopping.resolve(shop)
    fun setShop(f: (ShopState) -> ShopState) = Store.update { it.copy(shop = f(it.shop)) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        T("‹ Lista del súper", 14.sp, Muted, modifier = Modifier.padding(top = 8.dp).clickable { onBack() })
        T("🔁 Opciones de mi plan", 22.sp, bold = true)
        T("Elige cuántos días comerás cada opción y la lista se recalcula sola.", 12.sp, Muted)

        Split("Post entreno", p.training, "Pan + plátano + miel", "200 kcal · C47", "Camote + miel", "218 kcal · C52", p.postPan) { v -> setShop { it.copy(postPan = v) } }
        Split("Comida #2 · proteína", p.days, "Pollo 160 g", "192 kcal · P36", "Camarón 140 g", "119 kcal · P28", p.pollo) { v -> setShop { it.copy(pollo = v) } }
        Split("Comida #3 · batido", p.days, "Fresas 120 g", "38 kcal", "Blueberry 70 g", "40 kcal", p.fresas) { v -> setShop { it.copy(fresas = v) } }
        Split("Cena", p.days, "Sándwich de pollo", "≈450 kcal · P47", "Arrachera", "≈500 kcal · P48", p.sandwich) { v -> setShop { it.copy(sandwich = v) } }

        Card {
            T("Sin opciones para elegir", 14.sp, bold = true)
            T("• Desayuno: 1 huevo, 140 g de claras, 25 g de mozzarella, vegetales y 3 tortillas (o 1/2 birote).", 12.sp, modifier = Modifier.padding(top = 4.dp))
            T("• Comida #2: siempre con 120 g de arroz o pasta y vegetales.", 12.sp)
            T("• Vegetales libres: cebolla, jitomate, chiles, espinaca, champiñón, ejotes, espárragos, brócoli, calabacita, lechuga.", 12.sp)
            T("• Bebidas libres: agua de limón, jamaica, alfalfa, pepino, café americano y té.", 12.sp)
        }
        MainBtn("Ver lista actualizada") { onBack() }
    }
}

@Composable
private fun Split(
    title: String, total: Int,
    aName: String, aInfo: String, bName: String, bInfo: String,
    aDays: Int, onChange: (Int) -> Unit,
) {
    Card {
        Row { T(title, 14.sp, bold = true, modifier = Modifier.weight(1f)); T("$total días", 11.sp, Muted) }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlineBtn("$aName\n$aInfo", Lime, Modifier.weight(1f), filled = aDays == total) { onChange(total) }
            OutlineBtn("$bName\n$bInfo", Lime, Modifier.weight(1f), filled = aDays == 0) { onChange(0) }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            T("Combinar:", 12.sp, Muted, modifier = Modifier.weight(1f))
            T("−", 22.sp, Lime, modifier = Modifier.clickable { onChange((aDays - 1).coerceAtLeast(0)) }.padding(horizontal = 12.dp))
            T("${aName.substringBefore(" ")} $aDays · ${bName.substringBefore(" ")} ${total - aDays}", 13.sp, bold = true)
            T("+", 22.sp, Lime, modifier = Modifier.clickable { onChange((aDays + 1).coerceAtMost(total)) }.padding(horizontal = 12.dp))
        }
    }
}
