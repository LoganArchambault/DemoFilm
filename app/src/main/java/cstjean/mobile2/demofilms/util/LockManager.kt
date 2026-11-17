package cstjean.mobile2.demofilms.util

import android.os.SystemClock
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object LockManager : DefaultLifecycleObserver {
    private var tempsArrierePlan = 0L

    private val _verrouille = MutableStateFlow(true)
    val verrouille: StateFlow<Boolean> = _verrouille

    override fun onStop(owner: LifecycleOwner) {
        tempsArrierePlan = SystemClock.elapsedRealtime()
    }

    override fun onStart(owner: LifecycleOwner) {
        if (tempsArrierePlan > 0L && (SystemClock.elapsedRealtime() - tempsArrierePlan > 30_000L)) {
            _verrouille.value = true
        }
    }

    fun debloquer() {
        _verrouille.value = false
    }
}
