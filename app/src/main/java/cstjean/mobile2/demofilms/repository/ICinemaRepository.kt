package cstjean.mobile2.demofilms.repository

import cstjean.mobile2.demofilms.data.cinema.Cinema
import kotlinx.coroutines.flow.Flow

interface ICinemaRepository {
    fun observerCinemas(): Flow<List<Cinema>>
}
