package cstjean.mobile2.demofilms.viewmodel

import cstjean.mobile2.demofilms.data.Profil

data class ProfilUiState(
    val profil: Profil? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
