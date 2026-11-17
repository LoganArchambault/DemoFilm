package cstjean.mobile2.demofilms.sensors

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlin.math.sqrt

fun SensorManager.valeurs(
    capteur: Sensor,
    delai: Int = SensorManager.SENSOR_DELAY_GAME
): Flow<FloatArray> = callbackFlow {
    val ecouteur = object : SensorEventListener {
        override fun onSensorChanged(evenement: SensorEvent) {
            trySend(evenement.values.clone())
        }

        override fun onAccuracyChanged(capteur: Sensor, precision: Int) = Unit
    }

    registerListener(ecouteur, capteur, delai)
    awaitClose { unregisterListener(ecouteur) }
}

fun SensorManager.inclinaison(
    delai: Int = SensorManager.SENSOR_DELAY_GAME
): Flow<Offset> = flow {
    val accelerometre = getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return@flow
    var baseX: Float? = null
    var baseY: Float? = null
    val facteurAmplification = 6f

    valeurs(accelerometre, delai).collect { v ->
        if (baseX == null || baseY == null) {
            baseX = v[0]
            baseY = v[1]
        }
        val deltaX = v[0] - baseX!!
        val deltaY = v[1] - baseY!!
        emit(Offset(-deltaX * facteurAmplification, deltaY * facteurAmplification))
    }
}

fun SensorManager.secousses(
    delai: Int = SensorManager.SENSOR_DELAY_GAME,
    seuilG: Float = 2.5f,
    delaiMs: Long = 1000L
): Flow<Unit> = flow {
    val accelerometre = getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return@flow
    var derniere = 0L

    valeurs(accelerometre, delai).collect { v ->
        val force = sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]) / SensorManager.GRAVITY_EARTH
        val maintenant = SystemClock.elapsedRealtime()
        if (force > seuilG && maintenant - derniere > delaiMs) {
            derniere = maintenant
            emit(Unit)
        }
    }
}
