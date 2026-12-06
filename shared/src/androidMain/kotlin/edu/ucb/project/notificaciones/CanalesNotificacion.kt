package edu.ucb.project.notificaciones

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object CanalesNotificacion {
    const val CANAL_CONSULTAS = "canal_consultas"

    fun crear(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val consultas = NotificationChannel(
            CANAL_CONSULTAS,
            "Consultas",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Aviso cuando se envía una consulta a la inmobiliaria"
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(consultas)
    }
}
