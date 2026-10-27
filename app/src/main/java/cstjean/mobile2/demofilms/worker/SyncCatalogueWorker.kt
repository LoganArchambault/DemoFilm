package cstjean.mobile2.demofilms.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import cstjean.mobile2.demofilms.DemoFilmsApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class SyncCatalogueWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        Log.d(TAG, "Début de la synchronisation automatique du catalogue OMDb...")

        return@withContext try {
            val app = applicationContext as DemoFilmsApplication
            val repository = app.repository

            // Lancement de la vraie mise à jour à partir des titres de la BD
            val resultat = repository.rafraichirToutLeCatalogue()

            resultat.fold(
                onSuccess = { nbFilms ->
                    Log.d(TAG, "Synchronisation réussie pour $nbFilms film(s).")
                    Result.success()
                },
                onFailure = { exception ->
                    Log.e(TAG, "Erreur lors de la synchronisation", exception)
                    // Si la tentative échoue (ex: perte temporaire de réseau), on retente
                    if (runAttemptCount < 3) {
                        Result.retry()
                    } else {
                        Result.failure()
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Exception inattendue dans le Worker", e)
            Result.failure()
        }
    }

    companion object {
        private const val TAG = "SyncCatalogueWorker"
    }
}