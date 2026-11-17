package cstjean.mobile2.demofilms

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cstjean.mobile2.demofilms.ui.DemoFilmsApp
import cstjean.mobile2.demofilms.ui.screens.LockScreen
import cstjean.mobile2.demofilms.ui.theme.DemoFilmsTheme
import cstjean.mobile2.demofilms.util.BiometricAuthManager
import cstjean.mobile2.demofilms.util.LockManager

class MainActivity : FragmentActivity() {
    private val biometricAuthManager by lazy { BiometricAuthManager(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ProcessLifecycleOwner.get().lifecycle.addObserver(LockManager)
        enableEdgeToEdge()
        setContent {
            DemoFilmsTheme {
                val estVerrouille by LockManager.verrouille.collectAsStateWithLifecycle()

                LaunchedEffect(estVerrouille) {
                    if (estVerrouille) {
                        lancerVerificationBiometrique()
                    }
                }

                if (estVerrouille) {
                    LockScreen(onRetryClick = { lancerVerificationBiometrique() })
                } else {
                    DemoFilmsApp()
                }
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