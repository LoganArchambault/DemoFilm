package cstjean.mobile2.demofilms.ui.components

import android.hardware.SensorManager
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import cstjean.mobile2.demofilms.R
import cstjean.mobile2.demofilms.sensors.inclinaison
import kotlin.math.roundToInt
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.State

@Composable
fun rememberInclinaison(
    enabled: Boolean = true,
    delai: Int = SensorManager.SENSOR_DELAY_GAME
): State<Offset> {
    val inclinaisonState = remember { mutableStateOf(Offset.Zero) }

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

@Composable
fun Affiche(
    posterUrl: String?,
    titreFilm: String,
    modifierSelonInclinaison: Boolean = false,
    modifier: Modifier = Modifier
) {
    val inclinaison by rememberInclinaison(enabled = modifierSelonInclinaison)

    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(posterUrl)
            .crossfade(true)
            .build(),
        contentDescription = stringResource(R.string.cd_affiche_film, titreFilm),
        placeholder = painterResource(R.drawable.img_baseline_local_movies_100),
        error = painterResource(R.drawable.img_baseline_local_movies_100),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .then(
                if (modifierSelonInclinaison) {
                    Modifier.offset {
                        IntOffset(
                            (inclinaison.x - 4).roundToInt(),
                            (inclinaison.y - 4).roundToInt()
                        )
                    }
                } else {
                    Modifier
                }
            )
    )
}
