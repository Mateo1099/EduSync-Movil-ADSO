package com.sena.adso.edusync.presentation.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.sena.adso.edusync.R
import com.sena.adso.edusync.TasksListActivity // Usaremos TasksListActivity como destino

// Implementación del servicio de mensajería de Firebase (FCM).
// CRÍTICO: Este servicio implementa el Patrón Observer al "escuchar" los mensajes del servidor.
class EduSyncMessagingService : FirebaseMessagingService() {

    private val CHANNEL_ID = "edusync_default_channel"
    private val CHANNEL_NAME = "Notificaciones Generales EduSync"

    /**
     * Se llama cuando la aplicación recibe un nuevo token de registro de FCM.
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Aquí se debe enviar el nuevo token al servidor de EduSync para que pueda enviar notificaciones
        // Log.d("FCM Token", "Nuevo token: $token")
    }

    /**
     * Se llama cuando se recibe un mensaje de FCM mientras la aplicación está en primer plano.
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Verificamos si el mensaje tiene datos de notificación
        remoteMessage.notification?.let {
            val title = it.title ?: "Nueva Alerta EduSync"
            val body = it.body ?: "Tienes un nuevo mensaje del sistema."
            sendNotification(title, body)
        }
    }

    /**
     * Muestra una notificación push al usuario.
     */
    private fun sendNotification(title: String, body: String) {
        // 1. Crear el Intent que se lanza al hacer clic en la notificación
        val intent = Intent(this, TasksListActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE // FLAG_IMMUTABLE es requerido en API 31+
        )

        // 2. Construir la Notificación
        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher) // Ícono de la app
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 3. Crear el Canal de Notificación (Obligatorio en Android 8.0/API 26+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        // 4. Mostrar la Notificación
        notificationManager.notify(0, notificationBuilder.build())
    }
}
