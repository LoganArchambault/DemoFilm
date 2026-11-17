package cstjean.mobile2.demofilms

import android.app.Application
import com.google.android.gms.location.LocationServices
import cstjean.mobile2.demofilms.database.FilmDatabase
import cstjean.mobile2.demofilms.network.RetrofitInstance
import cstjean.mobile2.demofilms.repository.FakeCinemaRepository
import cstjean.mobile2.demofilms.repository.FusedLocationRepository
import cstjean.mobile2.demofilms.repository.ICinemaRepository
import cstjean.mobile2.demofilms.repository.RoomFilmRepository
import kotlin.getValue

class DemoFilmsApplication : Application() {
    val database by lazy { FilmDatabase.getInstance(this) }

    // Récupération de l'API et invocation du constructeur
    val omdbApiService by lazy { RetrofitInstance.api }
    val repository by lazy { RoomFilmRepository(
        database.filmDao(),
        database.realisateurDao(),
        omdbApiService
    )}

    val cinemaRepository: ICinemaRepository by lazy { FakeCinemaRepository() }

    val locationRepository: FusedLocationRepository by lazy {
        FusedLocationRepository(LocationServices.getFusedLocationProviderClient(this))
    }
}
