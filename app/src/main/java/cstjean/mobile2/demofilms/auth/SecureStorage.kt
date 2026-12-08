package cstjean.mobile2.demofilms.auth

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object SecureStorage {

    private const val PREFS_NAME = "secure_film_prefs"
    private const val KEY_ALIAS = "gestionfilms_aes_key"

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    private var preferences: SharedPreferences? = null

    fun initialiser(context: Context) {
        preferences = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // Récupère la clé existante ou en génère une nouvelle.
    private fun obtenirCle(): SecretKey {

        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)

        val cleExistante = keyStore.getKey(KEY_ALIAS, null)

        if (cleExistante != null) {
            return cleExistante as SecretKey
        }

        val generateur = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        val specification = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .setKeySize(256)
            .build()

        generateur.init(specification)

        return generateur.generateKey()
    }

    // Chiffre et sauvegarde une valeur.
    fun enregistrer(cle: String, valeur: String) {

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(Cipher.ENCRYPT_MODE, obtenirCle())

        val donnees = cipher.doFinal(
            valeur.toByteArray(Charsets.UTF_8)
        )

        val donneesEncodees = Base64.encodeToString(
            donnees,
            Base64.NO_WRAP
        )

        val ivEncode = Base64.encodeToString(
            cipher.iv,
            Base64.NO_WRAP
        )

        preferences?.edit {
            putString(cle, donneesEncodees)
            putString("${cle}_iv", ivEncode)
        }
    }

    // Récupère et déchiffre une valeur.
    fun recuperer(cle: String): String? {
        return try {
            val prefs = preferences ?: return null

            val donneesEncodees = prefs.getString(cle, null) ?: return null
            val ivEncode = prefs.getString("${cle}_iv", null) ?: return null

            val donnees = Base64.decode(donneesEncodees, Base64.NO_WRAP)
            val iv = Base64.decode(ivEncode, Base64.NO_WRAP)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                obtenirCle(),
                GCMParameterSpec(128, iv)
            )

            val resultat = cipher.doFinal(donnees)
            String(resultat, Charsets.UTF_8)
        } catch (e: Exception) {
            // En cas de corruption, de modification du keystore ou d'erreur de clé,
            // on nettoie l'entrée corrompue pour éviter un crash en boucle.
            e.printStackTrace()
            supprimer(cle)
            null
        }
    }

    // Supprime une valeur.
    fun supprimer(cle: String) {
        preferences?.edit {
            remove(cle)
            remove("${cle}_iv")
        }
    }
}
