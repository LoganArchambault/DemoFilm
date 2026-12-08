package cstjean.mobile2.demofilms.auth

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object SessionManager {
    private const val KEY_TOKEN = "jwt_token"

    private val _jeton = MutableStateFlow<String?>(null)
    val jeton: StateFlow<String?> = _jeton.asStateFlow()

    val jetonCourant: String? get() = _jeton.value

    /**
     * Initialise le stockage sécurisé.
     */
    fun initialiser(context: Context) {
        SecureStorage.initialiser(context)

        try {
            _jeton.value = SecureStorage.recuperer(KEY_TOKEN)
        } catch (e: Exception) {
            e.printStackTrace()
            SecureStorage.supprimer(KEY_TOKEN)
            _jeton.value = null
        }
    }

    /**
     * Ouvre une session et sauvegarde le jeton.
     */
    fun ouvrirSession(jeton: String) {
        SecureStorage.enregistrer(KEY_TOKEN, jeton)
        _jeton.value = jeton
    }

    /**
     * Ferme la session.
     */
    fun fermerSession() {
        SecureStorage.supprimer(KEY_TOKEN)
        _jeton.value = null
    }
}
