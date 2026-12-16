package com.leilani.avance

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate

object Store {
    val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; prettyPrint = false }
    private lateinit var file: File
    lateinit var appContext: Context

    var data by mutableStateOf(AppData())
        private set

    fun init(ctx: Context) {
        appContext = ctx.applicationContext
        file = File(appContext.filesDir, "avance.json")
        data = try {
            if (file.exists()) json.decodeFromString(AppData.serializer(), file.readText()) else AppData()
        } catch (e: Exception) {
            // guarda una copia del archivo dañado y arranca limpio
            file.copyTo(File(appContext.filesDir, "avance-danado-${System.currentTimeMillis()}.json"), overwrite = true)
            AppData()
        }
    }

    @Synchronized
    fun update(f: (AppData) -> AppData) {
        data = f(data)
        save()
        Cloud.scheduleUpload()
    }

    private fun save() {
        val tmp = File(file.parentFile, "avance.json.tmp")
        tmp.writeText(json.encodeToString(AppData.serializer(), data))
        tmp.renameTo(file)
    }

    fun exportJson(): String = Json { encodeDefaults = true; prettyPrint = true }.encodeToString(AppData.serializer(), data)

    fun importJson(text: String) {
        val imported = json.decodeFromString(AppData.serializer(), text)
        update { imported }
    }

    fun hasAnyData() = data.days.isNotEmpty() || data.measures.isNotEmpty()

    // ---- ayudantes ----
    fun key(d: LocalDate) = d.toString()
    fun day(d: LocalDate): DayLog = data.days[key(d)] ?: DayLog()
    fun updateDay(d: LocalDate, f: (DayLog) -> DayLog) = update { it.copy(days = it.days + (key(d) to f(it.days[key(d)] ?: DayLog()))) }
}
