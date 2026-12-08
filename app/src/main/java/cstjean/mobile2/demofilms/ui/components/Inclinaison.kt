package cstjean.mobile2.demofilms.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.State
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import android.hardware.SensorManager
import androidx.lifecycle.compose.LocalLifecycleOwner
import cstjean.mobile2.demofilms.sensors.inclinaison

@Composable
fun rememberInclinaison(
    enabled: Boolean = true,
    delai: Int = SensorManager.SENSOR_DELAY_GAME
): State<Offset> {
    val inclinaisonState = remember { mutableStateOf(Offset.Zero) }

    // Si l'effet n'est pas activé, on s'arrête ici : aucun capteur n'est sollicité
    if (!enabled) {
        return inclinaisonState
    }

    val contexte = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(lifecycleOwner, delai) {
        val gestionnaire = contexte.getSystemService(SensorManager::class.java)
            ?: return@LaunchedEffect

        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lisse = Offset.Zero

            gestionnaire.inclinaison(delai).collect { cible ->
                lisse = lisse * 0.85f + cible * 0.15f
                inclinaisonState.value = lisse
            }
        }
    }

    return inclinaisonState
}
