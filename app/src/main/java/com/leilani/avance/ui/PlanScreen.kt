package com.leilani.avance.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.leilani.avance.*
import java.time.LocalDate

@Composable
fun PlanScreen(onLogin: () -> Unit = {}, openShop: () -> Unit = {}) {
    val data = Store.data
    val plan = data.plan
    val t = plan.targets
    val ctx = LocalContext.current

    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            try {
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(Store.exportJson().toByteArray()) }
                Toast.makeText(ctx, "Respaldo guardado", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(ctx, "No se pudo guardar: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    var pendingImport by remember { mutableStateOf<String?>(null) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pendingImport = try { ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.readText() } catch (e: Exception) { null }
        }
    }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) Reminders.scheduleAll(ctx)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
        Header("Desde ${plan.startDate}", plan.name)
        AccountCard(onLogin)
        OutlineBtn("🛒 Lista del súper y opciones de comida", Lime, Modifier.fillMaxWidth().padding(top = 10.dp)) { openShop() }

        Card {
            T("Metas diarias", 14.sp, bold = true)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TargetField("kcal", t.kcal, Modifier.weight(1.2f)) { v -> Store.update { it.copy(plan = it.plan.copy(targets = it.plan.targets.copy(kcal = v))) } }
                TargetField("Prot g", t.p, Modifier.weight(1f)) { v -> Store.update { it.copy(plan = it.plan.copy(targets = it.plan.targets.copy(p = v))) } }
                TargetField("Carbs g", t.c, Modifier.weight(1f)) { v -> Store.update { it.copy(plan = it.plan.copy(targets = it.plan.targets.copy(c = v))) } }
                TargetField("Grasa g", t.f, Modifier.weight(1f)) { v -> Store.update { it.copy(plan = it.plan.copy(targets = it.plan.targets.copy(f = v))) } }
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TargetField("Refeeds / mes", t.refeedsPerMonth, Modifier.weight(1f)) { v -> Store.update { it.copy(plan = it.plan.copy(targets = it.plan.targets.copy(refeedsPerMonth = v))) } }
                Spacer(Modifier.weight(1f))
            }
        }

        Card {
            T("💧 Agua", 14.sp, bold = true)
            T("Tu coach pide mínimo 1 L por cada 25 kg de peso.", 12.sp, Muted)
            var weight by remember { mutableStateOf(data.settings.weightKg?.let { fmtV(it) } ?: "") }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                NumField(weight, { v ->
                    weight = v
                    Store.update { it.copy(settings = it.settings.copy(weightKg = v.toD())) }
                }, Modifier.weight(1f), label = "Tu peso (kg)")
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    T("Calcular meta con mi peso", 12.sp)
                    Switch(data.settings.waterAuto, { on -> Store.update { it.copy(settings = it.settings.copy(waterAuto = on)) } })
                }
            }
            if (!data.settings.waterAuto || data.settings.weightKg == null) {
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    TargetField("Meta manual (ml)", t.waterMl, Modifier.weight(1f)) { v -> Store.update { it.copy(plan = it.plan.copy(targets = it.plan.targets.copy(waterMl = v))) } }
                    Spacer(Modifier.weight(1f))
                }
            }
            T("Meta actual: ${fmtV(Calc.waterGoal(data) / 1000.0)} L al día", 13.sp, Lime, bold = true, modifier = Modifier.padding(top = 6.dp))
        }

        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    T("⏰ Recordatorios", 14.sp, bold = true)
                    T("A la hora de cada comida, suplementos y agua.", 12.sp, Muted)
                }
                Switch(data.settings.reminders, { on ->
                    Store.update { it.copy(settings = it.settings.copy(reminders = on)) }
                    if (on) {
                        if (Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                        else Reminders.scheduleAll(ctx)
                    } else Reminders.cancelAll(ctx)
                })
            }
            Reminders.list.forEach { r -> T("${r.time} · ${r.title}", 12.sp, Muted, modifier = Modifier.padding(top = 3.dp)) }
        }

        Card {
            T("🍽️ Comidas del plan", 14.sp, bold = true)
            plan.meals.forEach { s ->
                T("${s.time} · ${s.name}" + if (s.trainingOnly) " (solo días de entreno)" else "", 13.sp, modifier = Modifier.padding(top = 6.dp))
                s.options.forEach { o ->
                    val m = Calc.optionMacros(o, null)
                    T("   ${o.name}: ${Calc.fmt(m.kcal)} kcal · P${Calc.fmt(m.p)} C${Calc.fmt(m.c)} G${Calc.fmt(m.f)}", 11.sp, Muted)
                }
            }
            T("Las calorías son estimadas con tablas de alimentos.", 11.sp, Muted, modifier = Modifier.padding(top = 6.dp))
        }

        Card {
            T("📝 Notas del coach", 14.sp, bold = true)
            plan.notes.forEach { T("• $it", 12.sp, modifier = Modifier.padding(top = 3.dp)) }
        }

        Card {
            T("💾 Respaldo", 14.sp, bold = true)
            T("Tus datos viven solo en este teléfono. Guarda un respaldo de vez en cuando (Drive, WhatsApp, correo). Las fotos no se incluyen.", 12.sp, Muted)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlineBtn("Exportar respaldo", Lime, Modifier.weight(1f)) { exporter.launch("avance-respaldo-${LocalDate.now()}.json") }
                OutlineBtn("Importar respaldo", Muted, Modifier.weight(1f)) { importer.launch(arrayOf("application/json", "*/*")) }
            }
        }
        T("Avance Leilani · versión ${versionName(ctx)}", 11.sp, Muted, modifier = Modifier.padding(top = 14.dp))
    }

    pendingImport?.let { text ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text("¿Importar respaldo?") },
            text = { Text("Esto reemplaza todos los datos actuales de la app por los del respaldo.") },
            confirmButton = {
                TextButton(onClick = {
                    try { Store.importJson(text); Toast.makeText(ctx, "Respaldo importado", Toast.LENGTH_SHORT).show() }
                    catch (e: Exception) { Toast.makeText(ctx, "Archivo no válido", Toast.LENGTH_LONG).show() }
                    pendingImport = null
                }) { Text("Importar") }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun TargetField(label: String, value: Int, modifier: Modifier, onSave: (Int) -> Unit) {
    var txt by remember(value) { mutableStateOf(value.toString()) }
    NumField(txt, { v -> txt = v; v.toD()?.toInt()?.let { if (it > 0) onSave(it) } }, modifier, label = label)
}

private fun versionName(ctx: android.content.Context): String =
    try { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "" } catch (e: Exception) { "" }
