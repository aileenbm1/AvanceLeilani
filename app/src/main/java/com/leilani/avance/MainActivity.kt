package com.leilani.avance

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.leilani.avance.ui.*
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val askNotif = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) Reminders.scheduleAll(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Store.init(this)
        Cloud.init(this)
        Reminders.createChannel(this)
        if (Store.data.settings.reminders) {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) askNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
            else Reminders.scheduleAll(this)
        }
        enableEdgeToEdge()
        setContent { AvanceTheme { App() } }
    }

    override fun onStop() {
        super.onStop()
        Cloud.uploadNow()
    }
}

sealed class Sub {
    data class Meal(val id: String) : Sub()
    data class Ex(val id: String) : Sub()
    data object Shop : Sub()
    data object ShopOptions : Sub()
}

@Composable
fun App() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var dateStr by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    val date = LocalDate.parse(dateStr)
    var sub by remember { mutableStateOf<Sub?>(null) }
    var showLogin by remember { mutableStateOf(!Cloud.loggedIn && !Cloud.sinCuenta) }
    if (showLogin) {
        Box(Modifier.fillMaxSize().background(Bg).systemBarsPadding()) { LoginScreen { showLogin = false } }
        return
    }

    BackHandler(enabled = sub != null || tab != 0) {
        if (sub != null) sub = null else tab = 0
    }

    val tabs = listOf("◉" to "Hoy", "🏋️" to "Rutina", "📅" to "Semana", "📈" to "Avance", "⚙️" to "Plan")
    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = androidx.compose.ui.graphics.Color(0xFF151715)) {
                tabs.forEachIndexed { i, (icon, label) ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i; sub = null },
                        icon = { Text(icon, fontSize = 20.sp) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = Lime, unselectedTextColor = Muted, indicatorColor = Lime.copy(alpha = 0.18f),
                        ),
                    )
                }
            }
        },
    ) { pad ->
        Box(Modifier.fillMaxSize().background(Bg).padding(pad)) {
            when (val s = sub) {
                is Sub.Meal -> MealScreen(date, s.id) { sub = null }
                is Sub.Ex -> ExerciseScreen(date, s.id, onBack = { sub = null }, onNext = { sub = Sub.Ex(it) })
                Sub.Shop -> ShopScreen(onBack = { sub = null }, openOptions = { sub = Sub.ShopOptions })
                Sub.ShopOptions -> ShopOptionsScreen { sub = Sub.Shop }
                null -> when (tab) {
                    0 -> HoyScreen(date, { dateStr = it.toString() }, { sub = Sub.Shop }) { sub = Sub.Meal(it) }
                    1 -> RutinaScreen(date, { dateStr = it.toString() }) { sub = Sub.Ex(it) }
                    2 -> SemanaScreen { d -> dateStr = d.toString(); tab = 0 }
                    3 -> AvanceScreen()
                    else -> PlanScreen(onLogin = { showLogin = true }, openShop = { sub = Sub.Shop })
                }
            }
        }
    }
}
