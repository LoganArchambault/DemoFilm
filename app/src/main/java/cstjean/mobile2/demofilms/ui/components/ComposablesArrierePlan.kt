package cstjean.mobile2.demofilms.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.work.*
import cstjean.mobile2.demofilms.service.ExportFilmsService
import cstjean.mobile2.demofilms.worker.SyncCatalogueWorker
import java.util.concurrent.TimeUnit

@Composable
fun SectionArrierePlanEtPermissions(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Observation de l'état du Worker dans l'UI
    val workInfos by WorkManager.getInstance(context)
        .getWorkInfosForUniqueWorkFlow("SyncCatalogueUnique")
        .collectAsState(initial = emptyList())

    val infoTravailActuel = workInfos.firstOrNull()

    // Configuration du Launcher pour la permission dangereuse POST_NOTIFICATIONS (Android 13+)
    val launcherPermissionNotification = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { estAccorde ->
        if (estAccorde) {
            demarrerServiceExportation(context)
        } else {
            Toast.makeText(
                context,
                "Permission refusée : L'exportation s'exécutera sans notification visuelle.",
                Toast.LENGTH_LONG
            ).show()
            demarrerServiceExportation(context)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Tâches d'arrière-plan & Services",
                style = MaterialTheme.typography.titleMedium
            )

            // Button 1 : Lancement du Foreground Service
            Button(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        launcherPermissionNotification.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        demarrerServiceExportation(context)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Exporter le catalogue (Foreground Service)")
            }

            Divider()

            // Button 2 : Planification du WorkManager sous contraintes
            OutlinedButton(
                onClick = {
                    val contraintes = Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .setRequiresBatteryNotLow(true)
                        .build()

                    val requeteTravail = PeriodicWorkRequestBuilder<SyncCatalogueWorker>(
                        15, TimeUnit.MINUTES
                    )
                        .setConstraints(contraintes)
                        .build()

                    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                        "SyncCatalogueUnique",
                        ExistingPeriodicWorkPolicy.REPLACE,
                        requeteTravail
                    )

                    Toast.makeText(context, "Tâche WorkManager programmée !", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Programmer Sync Auto (WorkManager)")
            }

            // Indication visuelle du statut du Worker
            infoTravailActuel?.let { info ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Statut WorkManager :", style = MaterialTheme.typography.bodySmall)
                    Badge {
                        Text(info.state.name)
                    }
                }
            }
        }
    }
}

private fun demarrerServiceExportation(context: Context) {
    val intent = Intent(context, ExportFilmsService::class.java).apply {
        putExtra("EXTRA_FORMAT", "JSON")
    }
    ContextCompat.startForegroundService(context, intent)
}