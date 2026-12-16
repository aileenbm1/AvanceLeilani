package com.leilani.avance.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leilani.avance.*
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val short = DateTimeFormatter.ofPattern("d MMM", es)
private fun lbl(k: String) = LocalDate.parse(k).format(short)

@Composable
fun AvanceScreen() {
    val data = Store.data
    val plan = data.plan
    val ctx = LocalContext.current
    var weeksBack by remember { mutableIntStateOf(8) }
    var showMeasure by remember { mutableStateOf(false) }
    var exId by remember { mutableStateOf("ju_hip") }
    var photoView by remember { mutableStateOf<Photo?>(null) }
    val today = LocalDate.now()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            val dir = File(ctx.filesDir, "fotos").apply { mkdirs() }
            val f = File(dir, "foto-${System.currentTimeMillis()}.jpg")
            ctx.contentResolver.openInputStream(uri)?.use { input -> f.outputStream().use { input.copyTo(it) } }
            Store.update { it.copy(photos = it.photos + Photo(today.toString(), f.name)) }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Header("Últimas $weeksBack semanas", "Mi avance")
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(4 to "Mes", 8 to "2 meses", 13 to "3 meses", 52 to "Año").forEach { (w, l) ->
                Pill(l, if (weeksBack == w) Lime else Muted) { weeksBack = w }
            }
        }
        val from = today.minusWeeks(weeksBack.toLong())

        // Peso
        val weights = data.measures.filter { it.weight != null && it.date >= from.toString() }.sortedBy { it.date }.map { lbl(it.date) to it.weight!! }
        Card {
            Row {
                T("Peso", 14.sp, bold = true, modifier = Modifier.weight(1f))
                if (weights.size >= 2) {
                    val d = weights.last().second - weights.first().second
                    T((if (d > 0) "+" else "") + fmtV(d) + " kg", 13.sp, if (d <= 0) Lime else Yellow)
                }
            }
            LineChart(weights, Lime, "kg")
        }

        // Semanas
        val weeks = (0 until minOf(weeksBack, 12)).map { Calc.weekStart(today).minusWeeks(it.toLong()) }.reversed()
        val weekStats = weeks.map { ws ->
            val logs = (0..6).map { ws.plusDays(it.toLong()) }.filter { it <= today }
                .mapNotNull { d -> data.days[d.toString()]?.takeIf { Calc.hasData(it) } }
            val m = logs.map { Calc.dayMacros(plan, it) }
            Triple(ws.format(short), if (m.isEmpty()) 0.0 else m.map { it.p }.average(), if (m.isEmpty()) 0.0 else m.map { it.kcal }.average())
        }.filter { it.second > 0 }
        Card {
            Row { T("Proteína promedio por semana", 14.sp, bold = true, modifier = Modifier.weight(1f)); T("meta ${plan.targets.p} g", 11.sp, Muted) }
            BarChart(weekStats.map { it.first to it.second }, Blue, plan.targets.p.toDouble())
        }
        Card {
            Row { T("Calorías promedio por semana", 14.sp, bold = true, modifier = Modifier.weight(1f)); T("meta ${plan.targets.kcal}", 11.sp, Muted) }
            BarChart(weekStats.map { it.first to it.third }, Yellow, plan.targets.kcal.toDouble())
        }

        // Fuerza
        val exercises = PlanData.allExercises().filter { !it.timeBased }
        val ex = exercises.firstOrNull { it.id == exId } ?: exercises.first()
        val strength = data.days.toSortedMap().filter { it.key >= from.toString() }
            .mapNotNull { (k, v) -> Calc.bestKg(v.workout[ex.id])?.let { lbl(k) to it } }
        var menu by remember { mutableStateOf(false) }
        Card {
            Row {
                T("Fuerza · ${ex.name}", 14.sp, bold = true, modifier = Modifier.weight(1f))
                if (strength.size >= 2) {
                    val d = strength.last().second - strength.first().second
                    T((if (d >= 0) "+" else "") + fmtV(d) + " kg", 13.sp, if (d >= 0) Lime else Yellow)
                }
            }
            Box {
                T("Cambiar ejercicio ▾", 12.sp, Lime, modifier = Modifier.padding(top = 4.dp).clickable { menu = true })
                DropdownMenu(menu, { menu = false }) {
                    exercises.forEach { e ->
                        DropdownMenuItem(text = { Text(e.name, fontSize = 13.sp) }, onClick = { exId = e.id; menu = false })
                    }
                }
            }
            LineChart(strength, Yellow, "kg (mejor serie)", 90)
        }

        // Medidas
        val ms = data.measures.sortedBy { it.date }
        Card {
            Row { T("Medidas (cm)", 14.sp, bold = true, modifier = Modifier.weight(1f)); T("cada domingo", 11.sp, Muted) }
            val last = ms.lastOrNull()
            val first = ms.firstOrNull()
            if (last == null) T("Registra tu peso y medidas para empezar.", 12.sp, Muted, modifier = Modifier.padding(top = 6.dp))
            else {
                T("Última: ${lbl(last.date)}", 11.sp, Muted)
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    MeasureStat("Cintura", last.waist, first?.waist, lowerIsBetter = true)
                    MeasureStat("Cadera", last.hip, first?.hip)
                    MeasureStat("Pierna", last.leg, first?.leg)
                    MeasureStat("Brazo", last.arm, first?.arm)
                }
            }
            MainBtn("➕ Registrar peso y medidas") { showMeasure = true }
        }

        // Fotos
        Card {
            Row { T("📸 Fotos de progreso", 14.sp, bold = true, modifier = Modifier.weight(1f)); T("${data.photos.size}", 12.sp, Muted) }
            if (data.photos.isNotEmpty()) {
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.photos.sortedBy { it.date }.forEach { p ->
                        Column {
                            PhotoThumb(p, Modifier.size(96.dp, 128.dp).clickable { photoView = p })
                            T(lbl(p.date), 10.sp, Muted)
                        }
                    }
                }
            }
            OutlineBtn("Agregar foto", Lime, Modifier.fillMaxWidth().padding(top = 10.dp)) {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        }
    }

    if (showMeasure) MeasureDialog(onDismiss = { showMeasure = false }) { m ->
        Store.update { d ->
            d.copy(
                measures = d.measures.filter { it.date != m.date } + m,
                settings = if (m.weight != null) d.settings.copy(weightKg = m.weight) else d.settings,
            )
        }
        showMeasure = false
    }
    photoView?.let { p ->
        AlertDialog(
            onDismissRequest = { photoView = null },
            text = { PhotoThumb(p, Modifier.fillMaxWidth().heightIn(max = 520.dp)) },
            confirmButton = { TextButton(onClick = { photoView = null }) { Text("Cerrar") } },
            dismissButton = {
                TextButton(onClick = {
                    File(File(ctx.filesDir, "fotos"), p.file).delete()
                    Store.update { it.copy(photos = it.photos - p) }
                    photoView = null
                }) { Text("Borrar", color = RedC) }
            },
            title = { Text(lbl(p.date)) },
        )
    }
}

@Composable
private fun PhotoThumb(p: Photo, modifier: Modifier) {
    val ctx = LocalContext.current
    val bmp = remember(p.file) {
        val f = File(File(ctx.filesDir, "fotos"), p.file)
        val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
        if (f.exists()) BitmapFactory.decodeFile(f.path, opts)?.asImageBitmap() else null
    }
    if (bmp != null) Image(bmp, null, modifier.clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
    else Box(modifier) { T("Sin foto", 11.sp, Muted) }
}

@Composable
private fun MeasureStat(name: String, v: Double?, first: Double?, lowerIsBetter: Boolean = false) {
    Column {
        T(name, 12.sp, Muted)
        Row {
            T(v?.let { fmtV(it) } ?: "–", 15.sp, bold = true)
            if (v != null && first != null && v != first) {
                val d = v - first
                val good = if (lowerIsBetter) d < 0 else d > 0
                T(" " + (if (d > 0) "+" else "") + fmtV(d), 11.sp, if (good) Lime else Yellow)
            }
        }
    }
}

@Composable
private fun MeasureDialog(onDismiss: () -> Unit, onSave: (Measure) -> Unit) {
    val last = Store.data.measures.maxByOrNull { it.date }
    var w by remember { mutableStateOf(last?.weight?.let { fmtV(it) } ?: Store.data.settings.weightKg?.let { fmtV(it) } ?: "") }
    var waist by remember { mutableStateOf("") }
    var hip by remember { mutableStateOf("") }
    var leg by remember { mutableStateOf("") }
    var arm by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Peso y medidas de hoy") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                NumField(w, { w = it }, Modifier.fillMaxWidth(), label = "Peso (kg)")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumField(waist, { waist = it }, Modifier.weight(1f), placeholder = last?.waist?.let { fmtV(it) } ?: "", label = "Cintura")
                    NumField(hip, { hip = it }, Modifier.weight(1f), placeholder = last?.hip?.let { fmtV(it) } ?: "", label = "Cadera")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NumField(leg, { leg = it }, Modifier.weight(1f), placeholder = last?.leg?.let { fmtV(it) } ?: "", label = "Pierna")
                    NumField(arm, { arm = it }, Modifier.weight(1f), placeholder = last?.arm?.let { fmtV(it) } ?: "", label = "Brazo")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(Measure(LocalDate.now().toString(), w.toD(), waist.toD(), hip.toD(), leg.toD(), arm.toD()))
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
