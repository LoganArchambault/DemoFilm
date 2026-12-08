package cstjean.mobile2.demofilms.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cstjean.mobile2.demofilms.data.cinema.CinemaProche
import cstjean.mobile2.demofilms.viewmodel.CinemasUiState
import cstjean.mobile2.demofilms.viewmodel.CinemasViewModel

enum class PermissionLocalisation { INCONNUE, PRECISE, APPROXIMATIVE, REFUSEE }

private fun etatInitial(contexte: Context): PermissionLocalisation = when {
    ContextCompat.checkSelfPermission(contexte, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED -> PermissionLocalisation.PRECISE
    ContextCompat.checkSelfPermission(contexte, Manifest.permission.ACCESS_COARSE_LOCATION)
            == PackageManager.PERMISSION_GRANTED -> PermissionLocalisation.APPROXIMATIVE
    else -> PermissionLocalisation.INCONNUE
}

@Composable
fun CinemasScreen(
    modifier: Modifier = Modifier,
    viewModel: CinemasViewModel = viewModel(),
    onBackClick: () -> Unit = {}
) {
    val contexte = LocalContext.current
    var etatPermission by remember { mutableStateOf(etatInitial(contexte)) }

    // Informer le ViewModel dès le départ si la permission est déjà accordée (ex: au retour sur l'écran)
    val permissionInitiale = etatPermission == PermissionLocalisation.PRECISE ||
            etatPermission == PermissionLocalisation.APPROXIMATIVE
    viewModel.setPermissionAccordee(permissionInitiale)

    val lanceur = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultats ->
        etatPermission = when {
            resultats[Manifest.permission.ACCESS_FINE_LOCATION] == true -> PermissionLocalisation.PRECISE
            resultats[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> PermissionLocalisation.APPROXIMATIVE
            else -> PermissionLocalisation.REFUSEE
        }

        // Informer le ViewModel que l'utilisateur vient d'accorder la permission
        val accordee = etatPermission == PermissionLocalisation.PRECISE ||
                etatPermission == PermissionLocalisation.APPROXIMATIVE
        viewModel.setPermissionAccordee(accordee)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            CinemasTopAppBar(onBackClick = onBackClick)
        }
    ) { innerPadding ->
        CinemasContent(
            etatPermission = etatPermission,
            uiState = uiState,
            modifier = modifier.padding(innerPadding),
            onActiverLocalisation = {
                lanceur.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onContinuerSansPosition = {
                etatPermission = PermissionLocalisation.REFUSEE
                viewModel.setPermissionAccordee(false)
            }
        )
    }
}

@Composable
private fun CinemasContent(
    etatPermission: PermissionLocalisation,
    uiState: CinemasUiState,
    modifier: Modifier = Modifier,
    onActiverLocalisation: () -> Unit,
    onContinuerSansPosition: () -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        when (etatPermission) {
            PermissionLocalisation.INCONNUE -> {
                ExplicationLocalisation(
                    onActiver = onActiverLocalisation,
                    onContinuerSansPosition = onContinuerSansPosition
                )
            }
            PermissionLocalisation.PRECISE, PermissionLocalisation.APPROXIMATIVE -> {
                if (etatPermission == PermissionLocalisation.APPROXIMATIVE) {
                    Text(
                        text = "Position approximative : les distances sont indicatives.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                when {
                    uiState.isLoading -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Text("Recherche de votre position…", modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                    uiState.errorMessage != null -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                    else -> {
                        CinemasList(cinemas = uiState.cinemas)
                    }
                }
            }
            PermissionLocalisation.REFUSEE -> {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cinémas", style = MaterialTheme.typography.headlineSmall)
                    Text("Position inconnue : liste alphabétique.")
                    Spacer(modifier = Modifier.padding(top = 8.dp))
                    CinemasList(cinemas = uiState.cinemas.sortedBy { it.cinema.nom })
                }
            }
        }
    }
}

@Composable
private fun ExplicationLocalisation(onActiver: () -> Unit, onContinuerSansPosition: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Trouver les cinémas près de vous", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Votre position sert seulement à calculer la distance. Elle n'est ni conservée ni transmise.",
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Button(onClick = onActiver, modifier = Modifier.fillMaxWidth()) {
            Text("Activer la localisation")
        }
        TextButton(onClick = onContinuerSansPosition, modifier = Modifier.fillMaxWidth()) {
            Text("Continuer sans position")
        }
    }
}

@Composable
private fun CinemasList(
    cinemas: List<CinemaProche>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(cinemas) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(item.cinema.nom, fontWeight = FontWeight.Bold)
                        Text(item.cinema.ville)
                        Text(
                            item.distanceKm
                                ?.let { "À %.1f km".format(it) }
                                ?: "Distance inconnue"
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CinemasTopAppBar(
    onBackClick: () -> Unit
) {
    TopAppBar(
        title = { Text("Cinémas près de moi") },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour"
                )
            }
        },
        windowInsets = WindowInsets(0, 0, 0, 0)
    )
}
