package com.leilani.avance

import kotlinx.serialization.Serializable

// ---------- Plan (lo que manda el coach) ----------

@Serializable
data class FoodItem(
    val name: String,
    val qty: String,
    val grams: Double? = null, // si tiene gramos se puede ajustar
    val kcal: Double = 0.0,
    val p: Double = 0.0,
    val c: Double = 0.0,
    val f: Double = 0.0,
)

@Serializable
data class MealOption(val name: String, val items: List<FoodItem>)

@Serializable
data class MealSlot(
    val id: String,
    val name: String,
    val time: String, // "10:00" o "Post"
    val trainingOnly: Boolean = false,
    val options: List<MealOption>,
)

@Serializable
data class Supplement(
    val id: String,
    val name: String,
    val dose: String,
    val moment: String,
    val trainingOnly: Boolean = false,
)

@Serializable
data class Targets(
    val kcal: Int = 1650,
    val p: Int = 150,
    val c: Int = 175,
    val f: Int = 30,
    val waterMl: Int = 2600,
    val refeedsPerMonth: Int = 4,
)

@Serializable
data class DietPlan(
    val name: String,
    val startDate: String,
    val targets: Targets,
    val meals: List<MealSlot>,
    val supplements: List<Supplement>,
    val notes: List<String>,
)

// ---------- Registro del día ----------

@Serializable
data class Extra(val name: String, val kcal: Double, val p: Double, val c: Double, val f: Double)

@Serializable
data class MealLog(
    val done: Boolean = false,
    val option: Int = 0,
    val grams: Map<Int, Double> = emptyMap(), // índice de ingrediente -> gramos usados
)

@Serializable
data class SetLog(val kg: String = "", val reps: String = "", val done: Boolean = false, val feel: Int = 0)

@Serializable
data class DayLog(
    val meals: Map<String, MealLog> = emptyMap(),
    val extras: List<Extra> = emptyList(),
    val waterMl: Int = 0,
    val supplements: Set<String> = emptySet(),
    val dayType: String = "normal", // normal | refeed | libre
    val dayNote: String = "",
    val sleepH: Double = 0.0,
    val energy: Int = 0,
    val mood: Int = 0,
    val workout: Map<String, List<SetLog>> = emptyMap(),
    val cardioDone: Boolean = false,
    val preDone: Boolean = false,
    val electrolytesDone: Boolean = false,
)

@Serializable
data class Measure(
    val date: String,
    val weight: Double? = null,
    val waist: Double? = null,
    val hip: Double? = null,
    val leg: Double? = null,
    val arm: Double? = null,
)

@Serializable
data class Photo(val date: String, val file: String)

@Serializable
data class Settings(
    val weightKg: Double? = null,
    val waterAuto: Boolean = true,
    val reminders: Boolean = true,
)

@Serializable
data class ShopState(
    val period: Int = 15,
    val checked: Set<String> = emptySet(),
    val postPan: Int? = null,      // días de post entreno opción 1 (el resto camote)
    val pollo: Int? = null,        // días de comida #2 con pollo (el resto camarón)
    val fresas: Int? = null,       // días de batido con fresas (el resto blueberries)
    val sandwich: Int? = null,     // cenas de sándwich (el resto arrachera)
)

@Serializable
data class AppData(
    val version: Int = 1,
    val plan: DietPlan = PlanData.plan1(),
    val oldPlans: List<DietPlan> = emptyList(),
    val days: Map<String, DayLog> = emptyMap(),
    val measures: List<Measure> = emptyList(),
    val photos: List<Photo> = emptyList(),
    val settings: Settings = Settings(),
    val shop: ShopState = ShopState(),
)

// ---------- Rutina ----------

data class SetTemplate(val label: String, val target: String, val drop: Boolean = false)

data class Exercise(
    val id: String,
    val name: String,
    val tip: String,
    val sets: List<SetTemplate>,
    val note: String? = null,
    val timeBased: Boolean = false,
)

data class Block(val title: String, val subtitle: String, val exercises: List<Exercise>)

data class TrainingDay(
    val title: String,
    val emoji: String,
    val subtitle: String,
    val keys: List<String>,
    val restSec: Int,
    val blocks: List<Block>,
    val cardio: Boolean,
) {
    val exercises get() = blocks.flatMap { it.exercises }
}
