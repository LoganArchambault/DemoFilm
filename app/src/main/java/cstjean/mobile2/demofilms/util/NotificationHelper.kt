package cstjean.mobile2.demofilms.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import cstjean.mobile2.demofilms.R

class NotificationHelper(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    /**
     * Crée le canal de notification pour l'exportation des films.
     */
    fun creerCanalExport() {
        creerCanal(CHANNEL_EXPORT_ID, "Exportation de données",
            "Progression et résultats de l'exportation du catalogue de films",
            NotificationManager.IMPORTANCE_DEFAULT)
    }

    /**
     * Crée le canal de notification pour la synchronisation / push.
     */
    fun creerCanalPush() {
        creerCanal(
            CHANNEL_PUSH_ID, "Notifications push (Test Firebase)",
            "Canal utilisé pour les notifications push",
            NotificationManager.IMPORTANCE_DEFAULT)
    }

    /**
     * Crée le canal de notification à partir des informations fournies.
     */
    fun creerCanal(idCanal : String, nomCanal : String, descriptionCanal : String, importance : Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                idCanal,
                nomCanal,
                importance
            ).apply {
                description = descriptionCanal
            }
            notificationManager.createNotificationChannel(canal)
        }
    }

    /**
     * Construit la notification de progression pour le service foreground.
     */
    fun construireNotificationProgression(texte: String, progres: Int): Notification {
        return NotificationCompat.Builder(context, CHANNEL_EXPORT_ID)
            .setContentTitle("FilmsPro — Exportation")
            .setContentText(texte)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setProgress(100, progres, progres == 0)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    /**
     * Affiche ou met à jour la notification de progression.
     */
    fun notifierProgression(texte: String, progres: Int) {
        notificationManager.notify(NOTIFICATION_ID_EXPORT, construireNotificationProgression(texte, progres))
    }

    /**
     * Affiche la notification de succès avec l'action pour ouvrir le fichier.
     */
    fun afficherSuccesExport(nomFichier: String, pendingIntent: PendingIntent) {
        val notificationSucces = NotificationCompat.Builder(context, CHANNEL_EXPORT_ID)
            .setContentTitle("FilmsPro — Exportation")
            .setContentText("Exportation terminée : $nomFichier")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            //La notification disparaîtra automatiquement lorsqu'on touchera à celle-ci
            .setAutoCancel(true)
            .addAction(
                NotificationCompat.Action.Builder(
                    android.R.drawable.ic_menu_view,
                    "Ouvrir le fichier",
                    pendingIntent
                ).build()
            )
            .build()

        notificationManager.notify(NOTIFICATION_ID_RESULT, notificationSucces)
    }

    /**
     * Affiche la notification d'échec de l'exportation.
     */
    fun afficherErreurExport() {
        val notificationErreur = NotificationCompat.Builder(context, CHANNEL_EXPORT_ID)
            .setContentTitle("FilmsPro — Exportation")
            .setContentText("Échec de l'exportation")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            //La notification disparaîtra automatiquement lorsqu'on touchera à celle-ci
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_RESULT, notificationErreur)
    }

    /**
     * Affiche la notification reçue par Firebase.
     */
    fun afficherNotificationPush(titre: String, corps: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_PUSH_ID)
            .setSmallIcon(R.drawable.baseline_local_movies_24)
            .setContentTitle(titre)
            .setContentText(corps)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_PUSH, notification)
    }

    companion object {
        const val CHANNEL_EXPORT_ID = "export_films_channel"

        // Nouveau canal pour les notifications push
        const val CHANNEL_PUSH_ID = "canal_push_notification"

        const val NOTIFICATION_ID_EXPORT = 1001
        const val NOTIFICATION_ID_RESULT = 1002

        // Nouvel id pour une notification push.
        const val NOTIFICATION_ID_PUSH = 1003
    }
}
