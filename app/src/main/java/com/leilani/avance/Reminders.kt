package com.leilani.avance

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

data class Reminder(val id: Int, val time: String, val title: String, val text: String, val trainingOnly: Boolean = false)

object Reminders {
    const val CHANNEL = "recordatorios"

    val list = listOf(
        Reminder(1, "09:00", "☕ Buenos días", "Por la mañana solo café o té verde. Vitamina C y 2 omega 3."),
        Reminder(2, "10:00", "🍳 Desayuno", "Huevo, claras, mozzarella, vegetales y tortillas. Creatina 10 g."),
        Reminder(3, "12:00", "💧 Agua", "¿Cómo vas con tu agua? Registra lo que llevas."),
        Reminder(4, "14:00", "🍗 Comida #2", "Pollo o camarones con arroz o pasta y vegetales."),
        Reminder(5, "18:00", "🥤 Comida #3", "Tu batido: proteína ISO, cereal de arroz y fruta."),
        Reminder(6, "20:00", "💧 Agua", "Revisa que llegues a tu meta de agua de hoy."),
        Reminder(7, "22:00", "🌙 Cena", "Sándwich de pollo o arrachera. Omega 3 y magnesio después."),
    )

    fun createChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CHANNEL, "Recordatorios de comidas y suplementos", NotificationManager.IMPORTANCE_HIGH)
            ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun pending(ctx: Context, r: Reminder): PendingIntent {
        val i = Intent(ctx, ReminderReceiver::class.java).putExtra("id", r.id)
        return PendingIntent.getBroadcast(ctx, r.id, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun scheduleAll(ctx: Context) {
        if (!Store.data.settings.reminders) return
        list.forEach { schedule(ctx, it) }
    }

    fun schedule(ctx: Context, r: Reminder) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val t = LocalTime.parse(r.time)
        var at = LocalDateTime.of(LocalDate.now(), t)
        if (!at.isAfter(LocalDateTime.now())) at = at.plusDays(1)
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending(ctx, r))
    }

    fun cancelAll(ctx: Context) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        list.forEach { am.cancel(pending(ctx, it)) }
    }

    fun show(ctx: Context, r: Reminder) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(r.title)
            .setContentText(r.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(r.text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(ctx).notify(r.id, n)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        Store.init(ctx)
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == "android.intent.action.MY_PACKAGE_REPLACED") {
            Reminders.createChannel(ctx)
            Reminders.scheduleAll(ctx)
            return
        }
        val r = Reminders.list.firstOrNull { it.id == intent.getIntExtra("id", -1) } ?: return
        if (!Store.data.settings.reminders) return
        Reminders.createChannel(ctx)
        // No avisar de una comida que ya marcaste
        val today = Store.day(LocalDate.now())
        val mealId = when (r.id) { 2 -> "desayuno"; 4 -> "comida2"; 5 -> "comida3"; 7 -> "cena"; else -> null }
        val skip = (mealId != null && today.meals[mealId]?.done == true) ||
            (r.id in listOf(3, 6) && today.waterMl >= Calc.waterGoal(Store.data))
        if (!skip) Reminders.show(ctx, r)
        Reminders.schedule(ctx, r) // mañana a la misma hora
    }
}
