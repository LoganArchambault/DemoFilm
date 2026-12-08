package cstjean.mobile2.demofilms.repository

import android.annotation.SuppressLint
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import android.location.Location
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FusedLocationRepository(
    private val client: FusedLocationProviderClient
) {
    // Annotation pour ignorer l'avertissement de l'IDE :
    // La vérification des permissions est déléguée en amont à l'interface utilisateur
    // (la porte des permissions).
    @SuppressLint("MissingPermission")
    fun positions(): Flow<Location> = callbackFlow {

        // 1. Configuration de la requête de localisation
        val requete = LocationRequest.Builder(
            // PRIORITY_HIGH_ACCURACY force l'utilisation du GPS simulé.
            // Essentiel sur l'émulateur pour éviter d'utiliser le Wi-Fi/IP qui renvoie
            // la position par défaut (Californie). Sinon, PRIORITY_BALANCED_POWER_ACCURACY
            // est plus adéquat.
            Priority.PRIORITY_HIGH_ACCURACY,
            10_000L // Intervalle cible en millisecondes (10 secondes)
        )
            .setMinUpdateIntervalMillis(5_000L) // Intervalle minimal rapide (5 secondes)
            .setMinUpdateDistanceMeters(20f)    // Distance minimale en mètres avant de déclencher une mise à jour
            .build()

        // 2. Définition du callback pour écouter les mouvements en continu
        val callback = object : LocationCallback() {
            override fun onLocationResult(resultat: LocationResult) {
                // Dès qu'une nouvelle position est reçue, on la pousse (met en cache/émet) dans le Flow
                resultat.lastLocation?.let { trySend(it) }
            }
        }

        // 3. Démarrage effectif de l'écoute auprès du client de services de localisation
        Log.d("Localisation", "Démarrage des mises à jour")
        client.requestLocationUpdates(requete, callback, Looper.getMainLooper())

        // 4. Bloc de nettoyage obligatoire avec callbackFlow :
        // S'exécute automatiquement lorsque le Flow n'a plus d'observateurs actifs (grâce au WhileSubscribed).
        // C'est ce qui garantit l'économie de la batterie en coupant le GPS.
        awaitClose {
            Log.d("Localisation", "Arrêt des mises à jour")
            client.removeLocationUpdates(callback)
        }
    }
}
