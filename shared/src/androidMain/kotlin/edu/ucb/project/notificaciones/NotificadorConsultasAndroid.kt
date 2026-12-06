package edu.ucb.project.notificaciones

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import edu.ucb.project.consultas.domain.NotificadorConsultas

class NotificadorConsultasAndroid(
    private val context: Context
) : NotificadorConsultas {

    override fun consultaEnviada(tituloLote: String) {
        if (!tienePermiso()) {
            println("NotificadorConsultas: sin permiso POST_NOTIFICATIONS, no se muestra")
            return
        }

        CanalesNotificacion.crear(context)

        val texto = "Tu consulta sobre $tituloLote fue enviada. La inmobiliaria te contactará pronto."
        val id = System.currentTimeMillis().toInt()

        val notificacion = NotificationCompat.Builder(context, CanalesNotificacion.CANAL_CONSULTAS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Consulta enviada")
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(crearPendingIntent(id))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notificacion)
    }

    private fun crearPendingIntent(id: Int): PendingIntent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: return null
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK

        return PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun tienePermiso(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }
}
