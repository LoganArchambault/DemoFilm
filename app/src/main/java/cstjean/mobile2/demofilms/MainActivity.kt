package cstjean.mobile2.demofilms

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ProcessLifecycleOwner
import cstjean.mobile2.demofilms.ui.DemoFilmsApp
import cstjean.mobile2.demofilms.ui.screens.LockScreen
import cstjean.mobile2.demofilms.ui.theme.DemoFilmsTheme
import cstjean.mobile2.demofilms.util.BiometricAuthManager
import cstjean.mobile2.demofilms.util.LockManager

class MainActivity : FragmentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // On ne fait strictement rien si c'est accordé.
        // Optionnel : on peut éventuellement gérer le refus si besoin, ou tout ignorer.
        if (!isGranted) {
            // (Optionnel) Rien ou simple log
        }
    }

    private val biometricAuthManager by lazy { BiometricAuthManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Vérifier et demander la permission au démarrage (uniquement pour Android 13+)
        verifierEtDemanderPermissionNotification()

        // 1. Enregistrement de l'observateur global du cycle de vie du processus
        ProcessLifecycleOwner.get().lifecycle.addObserver(LockManager)

        enableEdgeToEdge()
        setContent {
            DemoFilmsTheme {
                // 2. On écoute l'état de verrouillage en temps réel
                val estVerrouille by LockManager.verrouille.collectAsState()

                // 3. Dès que l'application se verrouille, on déclenche la biométrie automatiquement
                LaunchedEffect(estVerrouille) {
                    if (estVerrouille) {
                        lancerVerificationBiometrique()
                    }
                }

                // 4. Routage de l'interface selon l'état
                if (estVerrouille) {
                    LockScreen(
                        onRetryClick = { lancerVerificationBiometrique() }
                    )
                } else {
                    DemoFilmsApp()
                }
            }
        }
    }

    private fun verifierEtDemanderPermissionNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun lancerVerificationBiometrique() {
        if (biometricAuthManager.canAuthenticate()) {
            biometricAuthManager.authenticate(
                title = "Vérification Biométrique",
                subtitle = "Démo en classe",
                onSuccess = {
                    Log.d("BIOMETRIC", "Succès depuis le manager !")
                    LockManager.debloquer()
                },
                onFailed = {
                    Log.d("BIOMETRIC", "Échec ponctuel")
                },
                onError = { code, msg ->
                    Log.e("BIOMETRIC", "Erreur [$code] : $msg")
                }
            )
        } else {
            Log.w("BIOMETRIC", "Biométrie non configurée.")
        }
    }
}
