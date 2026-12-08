package cstjean.mobile2.demofilms.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cstjean.mobile2.demofilms.data.cinema.CinemaProche
import cstjean.mobile2.demofilms.repository.FusedLocationRepository
import cstjean.mobile2.demofilms.repository.ICinemaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class CinemasViewModel(
    cinemaRepository: ICinemaRepository,
    locationRepository: FusedLocationRepository
) : ViewModel() {

    // Permet de savoir si la permission est accordée pour lancer ou non le GPS
    private val _permissionAccordee = MutableStateFlow(false)

    fun setPermissionAccordee(accordee: Boolean) {
        _permissionAccordee.value = accordee
    }

    private val _erreur = MutableStateFlow<String?>(null)

    // Le flux de positions ne s'active QUE si _permissionAccordee passe à true
    private val positions: Flow<Location?> = _permissionAccordee
        .flatMapLatest { accordee ->
            if (accordee) {
                locationRepository.positions()
                    .map<Location, Location?> { it }
                    .onStart { emit(null) }
                    .catch { e ->
                        _erreur.value = "Position indisponible"
                        emit(null)
                    }
            } else {
                flowOf(null) // Pas de GPS tant que la permission n'est pas là
            }
        }

    val uiState: StateFlow<CinemasUiState> = combine(
        cinemaRepository.observerCinemas(),
        positions,
        _erreur
    ) { cinemas, position, erreur ->
        val liste = cinemas
            .map { c -> CinemaProche(c, position?.let { distanceKm(it, c) }) }
            .sortedBy { it.distanceKm ?: Double.MAX_VALUE }

        CinemasUiState(
            cinemas = liste,
            // Si la permission n'est pas encore accordée, on n'est pas en "chargement GPS"
            isLoading = _permissionAccordee.value && position == null && erreur == null,
            errorMessage = erreur
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CinemasUiState(isLoading = false)
    )
}

private fun distanceKm(position: Location, cinema: cstjean.mobile2.demofilms.data.cinema.Cinema): Double {
    val resultat = FloatArray(1)
    Location.distanceBetween(
        position.latitude, position.longitude,
        cinema.latitude, cinema.longitude,
        resultat
    )
    return resultat[0] / 1000.0
}
