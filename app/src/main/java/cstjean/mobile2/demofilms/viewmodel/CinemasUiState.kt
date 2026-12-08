package cstjean.mobile2.demofilms.viewmodel

import cstjean.mobile2.demofilms.data.cinema.CinemaProche

data class CinemasUiState(
    val cinemas: List<CinemaProche> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
