package cstjean.mobile2.demofilms

import android.app.Application
import com.google.android.gms.location.LocationServices
import cstjean.mobile2.demofilms.auth.AuthRetrofitInstance
import cstjean.mobile2.demofilms.auth.SessionManager
import cstjean.mobile2.demofilms.auth.repository.ApiAuthRepository
import cstjean.mobile2.demofilms.database.FilmDatabase
import cstjean.mobile2.demofilms.network.RetrofitInstance
import cstjean.mobile2.demofilms.repository.FakeCinemaRepository
import cstjean.mobile2.demofilms.repository.FusedLocationRepository
import cstjean.mobile2.demofilms.repository.ICinemaRepository
import cstjean.mobile2.demofilms.repository.RoomFilmRepository
import cstjean.mobile2.demofilms.util.NotificationHelper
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

    val sessionManager by lazy { SessionManager }
    val authApi by lazy { AuthRetrofitInstance.authApi }

    val authRepository: ApiAuthRepository by lazy { ApiAuthRepository(authApi, SessionManager) }

    val cinemaRepository: ICinemaRepository by lazy { FakeCinemaRepository() }

    val locationRepository: FusedLocationRepository by lazy {
        FusedLocationRepository(LocationServices.getFusedLocationProviderClient(this))
    }

    override fun onCreate() {
        super.onCreate()

        // Initialisation de la session pour récupérer le jeton
        SessionManager.initialiser(this)

        NotificationHelper(this).creerCanalPush()
    }
}
