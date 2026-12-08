package cstjean.mobile2.demofilms.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cstjean.mobile2.demofilms.R
import cstjean.mobile2.demofilms.ui.theme.DemoFilmsTheme

@Composable
fun MediaCard(titre: String, annee: Int, note: Double, afficheUrl: String?, onDetailsClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 15.dp, shape = CutCornerShape(15.dp)),
        shape = CutCornerShape(15.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp), // Espacement interne de la carte
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Nouvelle affiche
            Affiche(
                posterUrl = afficheUrl,
                titreFilm = titre,
                modifier = Modifier
                    .width(80.dp)
                    .height(110.dp)
                    .clip(MaterialTheme.shapes.small)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    titre,
                    fontWeight = FontWeight.Bold
                )

                Text(stringResource(R.string.txt_annee, annee))
                Row {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = stringResource(R.string.cd_evaluation_etoile),
                        tint = Color(0xFFBD8328),
                        modifier = Modifier
                            .size(15.dp)
                            .align(Alignment.CenterVertically)
                    )
                    Text(
                        "${note}",
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                BtnDetails(
                    onClick = onDetailsClick
                )
            }
        }
    }
}

@Preview
@Composable
fun MediaCardPreview() {
    DemoFilmsTheme() {
        MediaCard(
            "Le Seigneur des Anneaux",
            2001,
            8.8,
            null,
            onDetailsClick = { System.out.println("Titre du film : Le Seigneur des Anneaux") })
    }
}
