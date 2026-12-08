package cstjean.mobile2.demofilms.data

data class Profil(val prenom: String, val nom: String, val courriel: String)

class IdentifiantsInvalidesException : Exception("Identifiants invalides")
class SessionExpireeException : Exception("Session expirée")
class ReseauIndisponibleException : Exception("Réseau indisponible")
