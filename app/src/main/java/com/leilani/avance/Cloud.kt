package com.leilani.avance

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Cuenta en la nube (Cloudflare Pages Functions + D1). */
object Cloud {
    const val DEFAULT_SERVER = "https://avanceleilani.le1.workers.dev"

    var server by mutableStateOf(DEFAULT_SERVER); private set
    var token by mutableStateOf(""); private set
    var email by mutableStateOf(""); private set
    var nombre by mutableStateOf(""); private set
    var lastSync by mutableStateOf(""); private set
    var sinCuenta by mutableStateOf(false); private set
    var syncError by mutableStateOf<String?>(null)

    val loggedIn get() = token.isNotBlank()
    private lateinit var ctx: Context
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pending: Job? = null

    private fun prefs() = ctx.getSharedPreferences("cuenta", Context.MODE_PRIVATE)

    fun init(c: Context) {
        ctx = c.applicationContext
        val p = prefs()
        server = (p.getString("server", DEFAULT_SERVER) ?: DEFAULT_SERVER).let { if (it.contains("pages.dev")) DEFAULT_SERVER else it }
        token = p.getString("token", "") ?: ""
        email = p.getString("email", "") ?: ""
        nombre = p.getString("nombre", "") ?: ""
        lastSync = p.getString("lastSync", "") ?: ""
        sinCuenta = p.getBoolean("sinCuenta", false)
    }

    private fun persist() {
        prefs().edit()
            .putString("server", server).putString("token", token).putString("email", email)
            .putString("nombre", nombre).putString("lastSync", lastSync).putBoolean("sinCuenta", sinCuenta)
            .apply()
    }

    fun changeServer(url: String) { server = url.trim().trimEnd('/'); persist() }
    fun continuarSinCuenta() { sinCuenta = true; persist() }

    class ApiError(msg: String, val code: Int) : Exception(msg)

    private fun call(method: String, path: String, body: JSONObject? = null): JSONObject {
        val url = URL(server.trimEnd('/') + "/api/" + path)
        val con = url.openConnection() as HttpURLConnection
        con.requestMethod = method
        con.connectTimeout = 15000
        con.readTimeout = 30000
        con.setRequestProperty("content-type", "application/json; charset=utf-8")
        if (token.isNotBlank()) con.setRequestProperty("authorization", "Bearer $token")
        if (body != null) {
            con.doOutput = true
            con.outputStream.use { it.write(body.toString().toByteArray()) }
        }
        val code = con.responseCode
        val text = (if (code in 200..299) con.inputStream else con.errorStream)?.bufferedReader()?.use { it.readText() } ?: ""
        val obj = try { JSONObject(text) } catch (e: Exception) { JSONObject().put("error", "Respuesta inesperada del servidor ($code)") }
        if (code !in 200..299) throw ApiError(obj.optString("error", "Error $code"), code)
        return obj
    }

    /** Registro o inicio de sesión. Devuelve los datos guardados en la nube (o null). */
    suspend fun auth(registro: Boolean, mail: String, pass: String, name: String): Pair<String?, String?> = withContext(Dispatchers.IO) {
        val body = JSONObject().put("email", mail).put("password", pass).put("nombre", name)
        val r = call("POST", if (registro) "registro" else "login", body)
        token = r.getString("token"); email = r.optString("email"); nombre = r.optString("nombre")
        sinCuenta = false
        persist()
        val d = call("GET", "datos")
        (if (d.isNull("datos")) null else d.getString("datos")) to (if (d.isNull("actualizado")) null else d.getString("actualizado"))
    }

    fun logout() {
        val t = token
        token = ""; email = ""; nombre = ""; lastSync = ""; sinCuenta = false
        persist()
        if (t.isNotBlank()) scope.launch {
            try {
                val con = URL(server.trimEnd('/') + "/api/salir").openConnection() as HttpURLConnection
                con.requestMethod = "POST"; con.setRequestProperty("authorization", "Bearer $t"); con.responseCode
            } catch (_: Exception) {}
        }
    }

    suspend fun upload(): Boolean = withContext(Dispatchers.IO) {
        if (!loggedIn) return@withContext false
        try {
            val r = call("PUT", "datos", JSONObject().put("datos", Store.json.encodeToString(AppData.serializer(), Store.data)))
            lastSync = r.optString("actualizado"); syncError = null; persist(); true
        } catch (e: ApiError) {
            if (e.code == 401) { token = ""; persist() }
            syncError = e.message; false
        } catch (e: Exception) {
            syncError = "Sin conexión"; false
        }
    }

    /** Sube los cambios unos segundos después de la última modificación. */
    fun scheduleUpload() {
        if (!loggedIn) return
        pending?.cancel()
        pending = scope.launch { delay(4000); upload() }
    }

    fun uploadNow() { if (loggedIn) scope.launch { upload() } }
}
