package cstjean.mobile2.demofilms.repository

import cstjean.mobile2.demofilms.BuildConfig
import cstjean.mobile2.demofilms.data.Film
import cstjean.mobile2.demofilms.database.dao.FilmDao
import cstjean.mobile2.demofilms.database.toEntity
import cstjean.mobile2.demofilms.database.toModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import cstjean.mobile2.demofilms.database.dao.RealisateurDao
import cstjean.mobile2.demofilms.database.entity.FilmEntity
import cstjean.mobile2.demofilms.database.entity.RealisateurEntity
import cstjean.mobile2.demofilms.network.OmdbApiService
import retrofit2.HttpException
import java.io.IOException

class RoomFilmRepository(
    private val filmDao: FilmDao,
    private val realisateurDao: RealisateurDao,
    private val apiService: OmdbApiService
) : IFilmRepository {
    override suspend fun chargerFilms(): List<Film> {
        return filmDao.chargerTousLesFilms().map { entity ->
            entity.toModel()
        }
    }

    override fun observerFilms(): Flow<List<Film>> {
        return filmDao.obtenirTousLesFilms().map { listeEntities ->
            listeEntities.map { entity -> entity.toModel() }
        }
    }

    override suspend fun trouverFilm(id: Int): Film? {
        return filmDao.trouverParId(id)?.toModel()
    }

    override suspend fun supprimerFilm(id: Int) {
        filmDao.supprimerParId(id)
    }

    override suspend fun ajouterFilm(film: Film) {
        filmDao.insererFilm(film.toEntity())
    }
    override suspend fun sauvegarderFilmAvecRealisateur(
        titre: String,
        annee: Int,
        note: Double,
        nomRealisateur: String,
        afficheUrl: String?
    ) {
        val nomRealisateur = nomRealisateur.trim()

        // 1. Gestion du réalisateur (existant ou nouveau)
        val realisateurId: Long? = if (nomRealisateur.isNotEmpty()) {
            val existant = realisateurDao.getRealisateurParNom(nomRealisateur)
            existant?.realisateurId ?: realisateurDao.insererRealisateur(RealisateurEntity(nom = nomRealisateur))
        } else {
            null
        }

        // 2. Vérification de l'existence du film
        val filmExistant = filmDao.getFilmParTitre(titre)

        if (filmExistant != null) {
            // LE FILM EXISTE : On met à jour ses propriétés en conservant son id
            val filmMisAJour = filmExistant.copy(
                titre = titre,
                annee = annee,
                note = note,
                realisateurId = realisateurId ?: filmExistant.realisateurId,
                afficheUrl = afficheUrl ?: filmExistant.afficheUrl
            )
            filmDao.mettreAJourFilm(filmMisAJour)
        } else {
            // LE FILM N'EXISTE PAS : On fait une nouvelle insertion
            val nouveauFilm = FilmEntity(
                titre = titre,
                annee = annee,
                note = note,
                realisateurId = realisateurId,
                afficheUrl = afficheUrl
            )
            filmDao.insererFilm(nouveauFilm)
        }
    }

    override suspend fun getDetailsFilm(
        filmId: Int
    ): Film? {
        return filmDao
            .getFilmAvecRealisateur(filmId)
            ?.toModel()
    }
    override suspend fun importerFilmDepuisApi(titre: String, apiKey: String): Result<Unit> {
        return try {
            // 1. Appel réseau
            val dto = apiService.chercherFilm(titre, apiKey)

            // 2. Extraction et nettoyage des données du DTO
            val titreFilm = dto.titre
            val anneeFilm = dto.annee.take(4).toIntOrNull() ?: 2024
            val noteFilm = dto.noteImdb?.toDoubleOrNull() ?: 0.0
            val afficheUrl = if (!dto.afficheUrl.isNullOrBlank() && dto.afficheUrl != "N/A") dto.afficheUrl else null

            // OMDb sépare parfois les réalisateurs par une virgule, ou renvoie "N/A"
            val realisateur = dto.realisateur?.trim()
            val nomRealisateur = if (!realisateur.isNullOrEmpty() && realisateur != "N/A") {
                realisateur.split(",").first().trim()
            } else {
                ""
            }

            // 3. Réutilisation de la méthode existante !
            sauvegarderFilmAvecRealisateur(
                titre = titreFilm,
                annee = anneeFilm,
                note = noteFilm,
                nomRealisateur = nomRealisateur,
                afficheUrl = afficheUrl
            )

            Result.success(Unit)
        } catch (e: IOException) {
            Result.failure(Exception("Veuillez vérifier votre connexion Internet."))
        } catch (e: HttpException) {
            Result.failure(Exception("Erreur du serveur d'API : ${e.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun obtenirTousLesFilmsPourExport(): List<Film> {
        return filmDao.obtenirTousLesFilmsAvecRealisateurPourExportEtSync().map { it.toModel() }
    }

    override suspend fun rafraichirFilmDepuisOmdb(titre: String): Result<Unit> {
        return importerFilmDepuisApi(titre, BuildConfig.OMDBAPI_KEY)
    }

    override suspend fun rafraichirToutLeCatalogue(): Result<Int> {
        return try {
            // 1. Récupérer tous les films actuels
            val filmsLocaux = filmDao.obtenirTousLesFilmsAvecRealisateurPourExportEtSync()
            var compteurSucces = 0

            // 2. Parcourir chaque film et interroger l'API avec son titre
            for (item in filmsLocaux) {
                val titre = item.film.titre
                val resultat = rafraichirFilmDepuisOmdb(titre)

                if (resultat.isSuccess) {
                    compteurSucces++
                }
            }

            Result.success(compteurSucces)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
