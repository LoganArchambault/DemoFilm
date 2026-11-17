package cstjean.mobile2.demofilms.data.cinema

data class Cinema(
    val nom: String,
    val ville: String,
    val latitude: Double,
    val longitude: Double
)

data class CinemaProche(
    val cinema: Cinema,
    val distanceKm: Double?
)
