package cstjean.mobile2.demofilms.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Environment
import android.os.IBinder
import androidx.core.app.NotificationCompat
import cstjean.mobile2.demofilms.DemoFilmsApplication
import cstjean.mobile2.demofilms.R
import cstjean.mobile2.demofilms.data.Film
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ExportFilmsService : Service() {
    // Portée de coroutine liée à la durée de vie du service
    private val serviceScope = CoroutineScope(Dispatchers.IO /*+ SupervisorJob()*/)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        creerCanalNotification()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val format = intent?.getStringExtra("EXTRA_FORMAT") ?: "CSV"

        // 1. Démarrer immédiatement au premier plan
        val notificationInitiale = construireNotification("Préparation de l'exportation...", 0)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notificationInitiale, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, notificationInitiale)
        }

        // 2. Traitement d'exportation
        serviceScope.launch {
            try {
                val app = applicationContext as DemoFilmsApplication
                val repository = app.repository

                mettreAJourNotification("Lecture des films dans la base de données...", 20)
                val films = repository.obtenirTousLesFilmsPourExport()

                mettreAJourNotification("Génération du fichier ($format)...", 60)
                val cheminFichier = genererEtSauvegarderFichier(films, format)

                mettreAJourNotification("Exportation terminée : ${cheminFichier.name}", 100)
            } catch (e: Exception) {
                e.printStackTrace()
                mettreAJourNotification("Échec de l'exportation", 0)
            } finally {
                // Arrêt du service une fois le travail terminé
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private suspend fun genererEtSauvegarderFichier(films: List<Film>, format: String): File = withContext(Dispatchers.IO) {
        // Sélection du dossier cible (ex: Dossier Downloads public ou dossier propre à l'application)
        val dossierTelechargements = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!dossierTelechargements.exists()) {
            dossierTelechargements.mkdirs()
        }

        val nomFichier = "export_films_${System.currentTimeMillis()}.${format.lowercase()}"
        val fichierCible = File(dossierTelechargements, nomFichier)

        val contenuTextuel = if (format.equals("JSON", ignoreCase = true)) {
            // Format JSON simple
            StringBuilder().apply {
                append("[\n")
                films.forEachIndexed { index, film ->
                    append("  {\n")
                    append("    \"titre\": \"${film.titre}\",\n")
                    append("    \"annee\": ${film.annee},\n")
                    append("    \"note\": ${film.note},\n")
                    append("    \"realisateur\": \"${film.nomRealisateur ?: "Inconnu"}\"\n")
                    append("  }${if (index < films.size - 1) "," else ""}\n")
                }
                append("]")
            }.toString()
        } else {
            // Format CSV par défaut
            StringBuilder().apply {
                append("Titre;Annee;Note;Realisateur\n")
                films.forEach { film ->
                    append("\"${film.titre}\";${film.annee};${film.note};\"${film.nomRealisateur ?: ""}\"\n")
                }
            }.toString()
        }

        // Écriture réelle sur disque
        FileOutputStream(fichierCible).use { outputStream ->
            outputStream.write(contenuTextuel.toByteArray(Charsets.UTF_8))
        }

        return@withContext fichierCible
    }

    private fun creerCanalNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CHANNEL_ID,
                "Exportation de données",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Progression de l'exportation du catalogue de films"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    private fun construireNotification(texte: String, progres: Int): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("FilmsPro — Exportation")
            .setContentText(texte)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setProgress(100, progres, progres == 0)
            .setOngoing(progres < 100)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun mettreAJourNotification(texte: String, progres: Int) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, construireNotification(texte, progres))
    }

    companion object {
        const val CHANNEL_ID = "export_films_channel"
        const val NOTIFICATION_ID = 1001
    }
}