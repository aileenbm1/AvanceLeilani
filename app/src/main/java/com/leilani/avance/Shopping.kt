package com.leilani.avance

import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.roundToInt

data class ShopItem(val id: String, val name: String, val qty: String, val note: String = "", val swap: Boolean = false)
data class ShopCategory(val title: String, val emoji: String, val items: List<ShopItem>)

/** Días y elecciones ya resueltos para el periodo. */
data class ShopPlan(
    val days: Int, val training: Int,
    val postPan: Int, val pollo: Int, val fresas: Int, val sandwich: Int,
) {
    val postCamote get() = training - postPan
    val camaron get() = days - pollo
    val blue get() = days - fresas
    val arrachera get() = days - sandwich
}

object Shopping {
    fun trainingDays(days: Int, from: LocalDate = LocalDate.now()) =
        (0 until days).count { PlanData.isTraining(from.plusDays(it.toLong()).dayOfWeek) }

    fun resolve(s: ShopState): ShopPlan {
        val d = s.period
        val t = trainingDays(d)
        return ShopPlan(
            days = d, training = t,
            postPan = (s.postPan ?: 0).coerceIn(0, t),
            pollo = (s.pollo ?: d).coerceIn(0, d),
            fresas = (s.fresas ?: d).coerceIn(0, d),
            sandwich = (s.sandwich ?: ceil(d / 2.0).toInt()).coerceIn(0, d),
        )
    }

    private fun g(grams: Double): String =
        if (grams >= 1000) String.format(java.util.Locale.US, "%.1f kg", grams / 1000).replace(".0 kg", " kg") else "${(grams / 10).roundToInt() * 10} g"
    private fun ml(v: Double): String =
        if (v >= 1000) String.format(java.util.Locale.US, "%.1f L", v / 1000).replace(".0 L", " L") else "${v.roundToInt()} ml"
    private fun up(x: Double) = ceil(x - 1e-9).toInt()

    fun build(p: ShopPlan): List<ShopCategory> {
        val d = p.days.toDouble()
        fun items(vararg list: ShopItem?) = list.filterNotNull()
        return listOf(
            ShopCategory("Proteínas", "🍗", items(
                (160.0 * p.pollo + 160.0 * p.sandwich).takeIf { it > 0 }?.let { ShopItem("pollo", "Pechuga de pollo", g(it), "comida #2 y sándwich · en crudo") },
                (140.0 * p.camaron).takeIf { it > 0 }?.let { ShopItem("camaron", "Camarones", g(it), "comida #2 · en crudo", swap = true) },
                (200.0 * p.arrachera).takeIf { it > 0 }?.let { ShopItem("arrachera", "Arrachera marinada", g(it), "cena opción 2 · en crudo") },
                ShopItem("huevo", "Huevo", "${p.days} pzas", "desayuno"),
                ShopItem("claras", "Claras de huevo", ml(140 * d), "140 g por desayuno"),
                ShopItem("iso", "Proteína ISO", "${fmt(1.5 * d)} scoops", "batido"),
            )),
            ShopCategory("Lácteos", "🧀", items(
                ShopItem("mozzarella", "Queso mozzarella", g(25 * d), "desayuno"),
                (30.0 * p.sandwich).takeIf { it > 0 }?.let { ShopItem("phila", "Queso Philadelphia", "${up(it / 190)} barra(s)", "${g(it)} · sándwich") },
                ShopItem("almendra", "Leche de almendra vainilla sin azúcar", ml(250 * d), "batidos y licuados"),
            )),
            ShopCategory("Carbohidratos", "🍞", items(
                ShopItem("tortillas", "Tortillas de maíz", "${3 * p.days + 2 * p.arrachera} pzas", "o 1/2 birote en el desayuno"),
                ShopItem("arroz", "Arroz o pasta", g(120 * d / 2.7) + " crudo", "${g(120 * d)} ya cocido"),
                (2 * p.sandwich).takeIf { it > 0 }?.let { ShopItem("pan_integral", "Pan integral Oroweat", "${up(it / 20.0)} paquete(s)", "$it rebanadas") },
                p.postPan.takeIf { it > 0 }?.let { ShopItem("pan_blanco", "Pan blanco de caja", "${up(it / 20.0)} paquete(s)", "post entreno opción 1") },
                (200.0 * p.postCamote).takeIf { it > 0 }?.let { ShopItem("camote", "Camote morado", g(it), "post entreno opción 2", swap = true) },
                ShopItem("nestum", "Cereal de arroz Nestum o Gerber", "${up(30 * d / 300)} caja(s)", g(30 * d)),
                (25.0 * p.postPan + 15.0 * p.postCamote).takeIf { it > 0 }?.let { ShopItem("miel", "Miel de abeja", g(it), "post entreno") },
            )),
            ShopCategory("Frutas", "🍓", items(
                (120.0 * p.fresas).takeIf { it > 0 }?.let { ShopItem("fresas", "Fresas", g(it), "batido", swap = true) },
                (70.0 * p.blue).takeIf { it > 0 }?.let { ShopItem("blueberry", "Blueberries", g(it), "batido", swap = true) },
                p.postPan.takeIf { it > 0 }?.let { ShopItem("platano", "Plátano mediano", "${up(it / 2.0)} pzas", "1/2 por post entreno") },
                (120.0 * p.arrachera).takeIf { it > 0 }?.let { ShopItem("pina", "Piña", g(it), "cena opción 2") },
                ShopItem("limon", "Limones", "al gusto", "agua de limón"),
            )),
            ShopCategory("Verduras", "🥬", items(
                ShopItem("cebolla", "Cebolla", "${up(d / 4)} pzas"),
                ShopItem("jitomate", "Jitomate", "${up(d / 2)} pzas"),
                ShopItem("chiles", "Chile verde, güero, morrón y jalapeño", "al gusto"),
                ShopItem("espinaca", "Espinacas", "${up(d / 5)} bolsas"),
                ShopItem("champinon", "Champiñones", "${up(d / 5)} charolas"),
                p.sandwich.takeIf { it > 0 }?.let { ShopItem("lechuga", "Lechuga romana", "${up(it / 5.0)} pzas", "ensalada del sándwich") },
                p.arrachera.takeIf { it > 0 }?.let { ShopItem("verde_cena", "Ejotes, espárragos, brócoli y calabacitas", "para ${it} cenas", "cena opción 2") },
                ShopItem("pepino", "Pepino", "al gusto", "agua de pepino"),
            )),
            ShopCategory("Despensa", "🫙", items(
                ShopItem("aceite", "Aceite de coco, aguacate o canola", "1 botella"),
                ShopItem("cafe", "Café americano y té verde", "lo que uses"),
                ShopItem("stevia", "Stevia y canela", "lo que uses"),
                p.sandwich.takeIf { it > 0 }?.let { ShopItem("catsup", "Catsup sin azúcar y mostaza", "1 c/u") },
                ShopItem("jamaica", "Jamaica y alfalfa (aguas libres)", "al gusto"),
            )),
            ShopCategory("Suplementos", "💊", items(
                ShopItem("creatina", "Creatina", g(10 * d), "10 g al día"),
                ShopItem("omega", "Omega 3 1000 mg", "${4 * p.days} cápsulas", "2 mañana + 2 noche"),
                ShopItem("magnesio", "Magnesio glicinato 100 mg", "${4 * p.days} cápsulas", "4 en la noche"),
                ShopItem("vitc", "Vitamina C efervescente 1 g", "${p.days} tabletas"),
                p.training.takeIf { it > 0 }?.let { ShopItem("lipocide", "Lipocide (pre entreno)", "$it scoops") },
                p.training.takeIf { it > 0 }?.let { ShopItem("electrolitos", "Electrolitos efervescentes", "$it tabletas") },
            )),
        ).filter { it.items.isNotEmpty() }
    }

    private fun fmt(x: Double) = if (x == Math.floor(x)) x.toInt().toString() else String.format(java.util.Locale.US, "%.1f", x)
}
