package cstjean.mobile2.demofilms.repository

import cstjean.mobile2.demofilms.data.cinema.Cinema
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeCinemaRepository : ICinemaRepository {
    private val cinemas = listOf(
        Cinema("Cinéma RGFM Beloeil", "Belœil", 45.5926, -73.2035),
        Cinema("Cineplex Odeon Saint-Bruno", "Saint-Bruno-de-Montarville", 45.5225, -73.3431),
        Cinema("Cinéma RGFM Saint-Hyacinthe", "Saint-Hyacinthe", 45.6231, -72.9482),
        Cinema("Ciné Starz Longueuil", "Longueuil", 45.5310, -73.5180),
        Cinema("Cineplex Odeon Brossard Dix30 & VIP", "Brossard", 45.4457, -73.4343),
        Cinema("Ciné Starz Taschereau", "Greenfield Park", 45.5080, -73.4730),
        Cinema("StarCité Montréal", "Montréal", 45.5561, -73.5472),
        Cinema("Cinéma Cineplex Quartier Latin", "Montréal", 45.5146, -73.5635),
        Cinema("Cinéma du Parc", "Montréal", 45.5105, -73.5750),
        Cinema("Banque Scotia Montréal Cineplex", "Montréal", 45.4972, -73.5739),
        Cinema("Cinéma Beaubien", "Montréal", 45.5463, -73.5930),
        Cinema("Cinéma du Musée", "Montréal", 45.4981, -73.5822),
        Cinema("Cinéma Moderne", "Montréal", 45.5242, -73.5912),
        Cinema("Cineplex Forum & VIP", "Montréal", 45.4897, -73.5833),
        Cinema("Ciné Starz Lacordaire", "Saint-Léonard", 45.5823, -73.6124),
        Cinema("Ciné Starz Côte-des-Neiges", "Montréal", 45.4901, -73.6234),
        Cinema("Carrefour Angrignon Cineplex", "LaSalle", 45.4478, -73.6078),
        Cinema("Cineplex Royalmount", "Mont-Royal", 45.5034, -73.6591),
        Cinema("Ciné Starz Deluxe Cavendish", "Côte-Saint-Luc", 45.4743, -73.6681),
        Cinema("Guzzo Méga-Plex Terrebonne 14", "Terrebonne", 45.7061, -73.6381),
        Cinema("Cineplex Laval", "Laval", 45.5681, -73.7491),
        Cinema("Ciné Starz Deluxe Sources", "Dollard-des-Ormeaux", 45.4812, -73.8123),
        Cinema("Cinéma RGFM Sorel-Tracy", "Sorel-Tracy", 46.0345, -73.1234),
        Cinema("Cinéma St-Eustache", "Saint-Eustache", 45.5671, -73.8934),
        Cinema("Cineplex Kirkland", "Kirkland", 45.4512, -73.8561),
        Cinema("Cineplex Odeon Carrefour Dorion", "Vaudreuil-Dorion", 45.3981, -74.0342),
        Cinema("Cinéma Capitol Saint-Jean", "Saint-Jean-sur-Richelieu", 45.3044, -73.2511),
        Cinema("Cinéma 7", "Salaberry-de-Valleyfield", 45.2512, -74.1356),
        Cinema("Cinéma Beaumont", "Québec", 46.8234, -71.2234),
        Cinema("Cinéma Cartier", "Québec", 46.8045, -71.2341),
        Cinema("Cinéma Lido", "Lévis", 46.8012, -71.1789),
        Cinema("Cineplex Odeon Beauport", "Québec", 46.8512, -71.2145),
        Cinema("Le Clap Place Ste-Foy", "Québec", 46.7781, -71.2845),
        Cinema("Cineplex IMAX aux Galeries de la Capitale", "Québec", 46.8412, -71.2789),
        Cinema("Cineplex Odeon Sainte-Foy", "Québec", 46.7712, -71.2934),
        Cinema("Le Clap Loretteville", "Loretteville", 46.8512, -71.3456),
        Cinema("Cinéma Lumière", "Sainte-Marie", 46.4389, -71.0212),
        Cinema("Cinéma Pigalle", "Thetford Mines", 46.0912, -71.3045),
        Cinema("Cinéma Centre-Ville", "Saint-Georges", 46.1234, -70.6723),
        Cinema("Cinéma Élysée", "Granby", 45.4021, -72.7383),
        Cinema("Cinéma Princess", "Cowansville", 45.2345, -72.7412),
        Cinema("Cinéma RGFM Joliette", "Joliette", 46.0234, -73.4345),
        Cinema("Cinéma RGFM Drummondville", "Drummondville", 45.8812, -72.4856),
        Cinema("Capitol Drummondville RGFM", "Drummondville", 45.8856, -72.4812),
        Cinema("Carrefour du Nord", "Saint-Jérôme", 45.7812, -74.0123),
        Cinema("Ciné Trois-Rivières", "Trois-Rivières", 46.3512, -72.5456),
        Cinema("Cinéma Place Biermans", "Shawinigan", 46.5512, -72.7567),
        Cinema("Cinéma Figaro", "Amqui", 48.4689, -67.4345),
        Cinema("Cinéma Le Scénario", "La Pocatière", 47.3689, -70.0345),
        Cinema("Cinéma Princesse", "Rivière-du-Loup", 47.8345, -69.5345)
    )

    override fun observerCinemas(): Flow<List<Cinema>> = flowOf(cinemas)
}
