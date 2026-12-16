package com.leilani.avance

import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek
import kotlin.math.roundToInt

data class Macros(val kcal: Double = 0.0, val p: Double = 0.0, val c: Double = 0.0, val f: Double = 0.0) {
    operator fun plus(o: Macros) = Macros(kcal + o.kcal, p + o.p, c + o.c, f + o.f)
}

object Calc {
    fun itemMacros(item: FoodItem, grams: Double?): Macros {
        val factor = if (item.grams != null && grams != null && item.grams > 0) grams / item.grams else 1.0
        return Macros(item.kcal * factor, item.p * factor, item.c * factor, item.f * factor)
    }

    fun optionMacros(opt: MealOption, log: MealLog?): Macros =
        opt.items.foldIndexed(Macros()) { i, acc, it -> acc + itemMacros(it, log?.grams?.get(i)) }

    fun mealsFor(plan: DietPlan, date: LocalDate) =
        plan.meals.filter { !it.trainingOnly || PlanData.isTraining(date.dayOfWeek) }

    fun supplementsFor(plan: DietPlan, date: LocalDate) =
        plan.supplements.filter { !it.trainingOnly || PlanData.isTraining(date.dayOfWeek) }

    fun dayMacros(plan: DietPlan, log: DayLog): Macros {
        var m = Macros()
        for (slot in plan.meals) {
            val ml = log.meals[slot.id] ?: continue
            if (!ml.done) continue
            val opt = slot.options.getOrNull(ml.option) ?: slot.options.first()
            m += optionMacros(opt, ml)
        }
        for (e in log.extras) m += Macros(e.kcal, e.p, e.c, e.f)
        return m
    }

    fun mealsDone(plan: DietPlan, date: LocalDate, log: DayLog) =
        mealsFor(plan, date).count { log.meals[it.id]?.done == true }

    fun hasData(log: DayLog?) = log != null &&
        (log.meals.values.any { it.done } || log.extras.isNotEmpty() || log.waterMl > 0 || log.workout.isNotEmpty())

    fun allMealsDone(plan: DietPlan, date: LocalDate, log: DayLog?) =
        log != null && mealsDone(plan, date, log) == mealsFor(plan, date).size

    fun proteinOk(plan: DietPlan, log: DayLog) = dayMacros(plan, log).p >= plan.targets.p * 0.95

    fun waterGoal(d: AppData): Int {
        val w = d.settings.weightKg
        return if (d.settings.waterAuto && w != null && w > 0) ((w / 25.0) * 1000).roundToInt() else d.plan.targets.waterMl
    }

    fun streak(d: AppData, today: LocalDate): Int {
        var day = if (allMealsDone(d.plan, today, d.days[today.toString()])) today else today.minusDays(1)
        var n = 0
        while (allMealsDone(d.plan, day, d.days[day.toString()])) { n++; day = day.minusDays(1) }
        return n
    }

    fun weekStart(d: LocalDate): LocalDate = d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun workoutDone(day: TrainingDay?, log: DayLog?): Boolean {
        if (day == null || log == null) return false
        val total = day.exercises.size
        val done = day.exercises.count { ex -> log.workout[ex.id]?.any { it.done } == true }
        return total > 0 && done * 2 >= total
    }

    /** Última sesión anterior a [before] donde se registró el ejercicio. */
    fun previous(d: AppData, exId: String, before: LocalDate): List<SetLog>? =
        d.days.entries
            .filter { it.key < before.toString() && it.value.workout[exId]?.any { s -> s.kg.isNotBlank() } == true }
            .maxByOrNull { it.key }?.value?.workout?.get(exId)

    fun bestKg(sets: List<SetLog>?): Double? =
        sets?.filter { it.done || it.kg.isNotBlank() }?.mapNotNull { it.kg.replace(',', '.').toDoubleOrNull() }?.maxOrNull()

    fun fmt(x: Double) = x.roundToInt().toString()
    fun fmt1(x: Double): String = if (x == Math.floor(x)) x.toInt().toString() else String.format("%.1f", x)
}
