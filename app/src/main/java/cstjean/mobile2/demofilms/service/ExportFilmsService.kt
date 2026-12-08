package cstjean.mobile2.demofilms.service

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Environment
import android.os.IBinder
import androidx.core.content.FileProvider
import cstjean.mobile2.demofilms.DemoFilmsApplication
import cstjean.mobile2.demofilms.data.Film
import cstjean.mobile2.demofilms.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.time.Duration.Companion.seconds

class ExportFilmsService : Service() {
    // Portée de coroutine liée à la durée de vie du service
    private val serviceScope = CoroutineScope(Dispatchers.IO /*+ SupervisorJob()*/)

    // On déclare le NotificationHelper
    private lateinit var notificationHelper: NotificationHelper

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        // Le service est maintenant attaché au contexte, on peut initialiser le helper en toute sécurité
        notificationHelper = NotificationHelper(this)
        notificationHelper.creerCanalExport()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val format = intent?.getStringExtra("EXTRA_FORMAT") ?: "CSV"

        // 1. Démarrer immédiatement au premier plan
        val notificationInitiale = notificationHelper.construireNotificationProgression("Préparation de l'exportation...", 0)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NotificationHelper.NOTIFICATION_ID_EXPORT, notificationInitiale, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NotificationHelper.NOTIFICATION_ID_EXPORT, notificationInitiale)
        }

        // 2. Traitement d'exportation
        serviceScope.launch {
            try {
                val app = applicationContext as DemoFilmsApplication
                val repository = app.repository

                notificationHelper.notifierProgression("Lecture des films dans la base de données...", 20)
                val films = repository.obtenirTousLesFilmsPourExport()
                delay(3.seconds)
                notificationHelper.notifierProgression("Génération du fichier ($format)...", 60)
                val cheminFichier = genererEtSauvegarderFichier(films, format)
                delay(3.seconds)
                val pendingIntent = genererIntentTelechargement(cheminFichier, format)
                stopForeground(STOP_FOREGROUND_REMOVE)
                notificationHelper.afficherSuccesExport(cheminFichier.name, pendingIntent)
                //notificationHelper.notifierProgression("Exportation terminée : ${cheminFichier.name}", 100)
            } catch (e: Exception) {
                e.printStackTrace()
                stopForeground(STOP_FOREGROUND_REMOVE)
                notificationHelper.afficherErreurExport()
                //notificationHelper.notifierProgression("Échec de l'exportation", 0)
            } finally {
                // Arrêt du service une fois le travail terminé
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private fun genererIntentTelechargement(cheminFichier : File, format : String) : PendingIntent {
        // Création du PendingIntent pour ouvrir le fichier
        val fileUri = FileProvider.getUriForFile(
            this@ExportFilmsService,
            "${applicationContext.packageName}.fileprovider",
            cheminFichier
        )

        val intentOuvrir = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                fileUri,
                if (format.equals("JSON", ignoreCase = true)) "application/json" else "text/csv"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return PendingIntent.getActivity(
            this@ExportFilmsService,
            0,
            intentOuvrir,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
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
}
