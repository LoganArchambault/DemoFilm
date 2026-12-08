package cstjean.mobile2.demofilms.auth.repository

import cstjean.mobile2.demofilms.auth.AuthApiService
import cstjean.mobile2.demofilms.data.IdentifiantsInvalidesException
import cstjean.mobile2.demofilms.data.Profil
import cstjean.mobile2.demofilms.data.ReseauIndisponibleException
import cstjean.mobile2.demofilms.data.SessionExpireeException
import cstjean.mobile2.demofilms.auth.SessionManager
import cstjean.mobile2.demofilms.auth.dto.LoginRequestDto
import cstjean.mobile2.demofilms.auth.dto.toModel
import okio.IOException
import retrofit2.HttpException

class ApiAuthRepository(
    private val api: AuthApiService,
    private val session: SessionManager
) {

    suspend fun connexion(identifiant: String, motDePasse: String) {
        try {
            val reponse = api.connexion(LoginRequestDto(identifiant, motDePasse))
            session.ouvrirSession(reponse.accessToken)
        } catch (e: HttpException) {
            throw IdentifiantsInvalidesException()
        } catch (e: IOException) {
            throw ReseauIndisponibleException()
        }
    }

    suspend fun obtenirProfil(): Profil {
        try {
            return api.profil().toModel()
        } catch (e: HttpException) {
            if (e.code() == 401 || e.code() == 403) throw SessionExpireeException()
            throw e
        } catch (e: IOException) {
            throw ReseauIndisponibleException()
        }
    }

    fun deconnexion() = session.fermerSession()
}
