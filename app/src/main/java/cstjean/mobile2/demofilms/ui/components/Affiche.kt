package cstjean.mobile2.demofilms.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import cstjean.mobile2.demofilms.R
import kotlin.math.roundToInt

@Composable
fun Affiche(
    posterUrl: String?,
    titreFilm: String,
    modifierSelonInclinaison: Boolean = false,
    modifier: Modifier = Modifier
) {
    //Ajout de l'inclinaison
    val inclinaison by rememberInclinaison(enabled = modifierSelonInclinaison)

    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(posterUrl)
            .crossfade(true) // Effet de transition douce lors du chargement
            .build(),
        contentDescription = stringResource(R.string.cd_affiche_film, titreFilm),
        placeholder = painterResource(R.drawable.baseline_local_movies_24), // Image affichée pendant le chargement
        error = painterResource(R.drawable.baseline_local_movies_24), // Image affichée si l'URL est invalide ou sans réseau
        contentScale = ContentScale.Crop, // Ajuste l'image pour remplir l'espace sans déformer
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .then(
                // Appliquer le offset pour intégrer la parallaxe
                if (modifierSelonInclinaison) {
                    Modifier.offset {
                        IntOffset(
                            (inclinaison.x - 4).roundToInt(),
                            (inclinaison.y - 4).roundToInt()
                        )
                    }
                } else {
                    Modifier // Ne fait rien si c'est false
                }
            )
    )
}
