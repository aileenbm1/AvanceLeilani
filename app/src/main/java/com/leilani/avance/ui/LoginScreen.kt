package com.leilani.avance.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leilani.avance.*
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(onDone: () -> Unit) {
    var registro by remember { mutableStateOf(false) }
    var mail by remember { mutableStateOf(Cloud.email) }
    var pass by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showServer by remember { mutableStateOf(false) }
    var server by remember { mutableStateOf(Cloud.server) }
    var conflict by remember { mutableStateOf<String?>(null) } // datos en la nube por decidir
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(top = 60.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        T("🏋️", 56.sp)
        T("Mi Avance", 26.sp, bold = true)
        T(if (registro) "Crea tu cuenta para respaldar tu progreso en la nube" else "Inicia sesión para respaldar tu progreso en la nube", 14.sp, Muted, align = TextAlign.Center)
        Spacer(Modifier.height(26.dp))

        if (registro) {
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Tu nombre") }, singleLine = true)
            Spacer(Modifier.height(8.dp))
        }
        OutlinedTextField(
            mail, { mail = it.trim() }, Modifier.fillMaxWidth(), label = { Text("Correo electrónico") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            pass, { pass = it }, Modifier.fillMaxWidth(), label = { Text("Contraseña") }, singleLine = true,
            visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = { T(if (showPass) "🙈" else "👁", 18.sp, modifier = Modifier.clickable { showPass = !showPass }.padding(8.dp)) },
        )
        error?.let { T(it, 13.sp, RedC, modifier = Modifier.padding(top = 8.dp), align = TextAlign.Center) }

        MainBtn(if (busy) "Un momento…" else if (registro) "Crear cuenta" else "Iniciar sesión") {
            if (busy) return@MainBtn
            if (mail.isBlank() || pass.isBlank()) { error = "Escribe tu correo y contraseña"; return@MainBtn }
            busy = true; error = null
            scope.launch {
                try {
                    val (cloudData, _) = Cloud.auth(registro, mail, pass, name)
                    when {
                        cloudData == null -> { Cloud.upload(); onDone() }          // nube vacía: sube lo del teléfono
                        !Store.hasAnyData() -> { Store.importJson(cloudData); onDone() } // teléfono vacío: baja lo de la nube
                        else -> conflict = cloudData
                    }
                } catch (e: Cloud.ApiError) {
                    error = e.message
                } catch (e: Exception) {
                    error = "No me pude conectar al servidor. Revisa tu internet."
                } finally { busy = false }
            }
        }
        T(
            if (registro) "¿Ya tienes cuenta? Inicia sesión" else "¿No tienes cuenta? Crear cuenta", 14.sp, Lime,
            modifier = Modifier.padding(top = 16.dp).clickable { registro = !registro; error = null },
        )
        Spacer(Modifier.height(30.dp))
        T("Continuar sin cuenta", 13.sp, Muted, modifier = Modifier.clickable { Cloud.continuarSinCuenta(); onDone() }.padding(8.dp))
        T("Servidor", 11.sp, Muted, modifier = Modifier.clickable { showServer = !showServer }.padding(8.dp))
        if (showServer) {
            OutlinedTextField(server, { server = it; Cloud.changeServer(it) }, Modifier.fillMaxWidth(), label = { Text("Dirección de tu Cloudflare") }, singleLine = true)
        }
    }

    conflict?.let { cloud ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Ya tienes datos en la nube") },
            text = { Text("Este teléfono también tiene registros. ¿Cuáles quieres conservar?") },
            confirmButton = {
                TextButton(onClick = { Store.importJson(cloud); conflict = null; onDone() }) { Text("Los de la nube") }
            },
            dismissButton = {
                TextButton(onClick = { conflict = null; Cloud.uploadNow(); onDone() }) { Text("Los de este teléfono") }
            },
        )
    }
}

@Composable
fun AccountCard(onLogin: () -> Unit) {
    val scope = rememberCoroutineScope()
    var syncing by remember { mutableStateOf(false) }
    Card {
        T("👤 Cuenta", 14.sp, bold = true)
        if (Cloud.loggedIn) {
            T(if (Cloud.nombre.isNotBlank()) "${Cloud.nombre} · ${Cloud.email}" else Cloud.email, 13.sp)
            T(
                Cloud.syncError?.let { "⚠️ $it" } ?: if (Cloud.lastSync.isNotBlank()) "Respaldado en la nube: ${Cloud.lastSync} (UTC)" else "Aún sin respaldar",
                12.sp, if (Cloud.syncError != null) Yellow else Muted,
            )
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlineBtn(if (syncing) "Respaldando…" else "Respaldar ahora", Lime, Modifier.weight(1f)) {
                    syncing = true
                    scope.launch { Cloud.upload(); syncing = false }
                }
                OutlineBtn("Cerrar sesión", RedC, Modifier.weight(1f)) { Cloud.logout(); onLogin() }
            }
        } else {
            T("Sin cuenta: tus datos están solo en este teléfono.", 12.sp, Muted)
            OutlineBtn("Iniciar sesión o crear cuenta", Lime, Modifier.fillMaxWidth().padding(top = 8.dp)) { onLogin() }
        }
    }
}
