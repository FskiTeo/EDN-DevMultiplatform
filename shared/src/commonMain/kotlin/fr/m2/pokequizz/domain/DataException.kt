package fr.m2.pokequizz.domain

sealed class DataException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class Network(cause: Throwable) : DataException("Connexion impossible. Vérifiez votre réseau.", cause)
    class NotFound(cause: Throwable) : DataException("Ressource introuvable.", cause)
    class Server(cause: Throwable) : DataException("Le serveur ne répond pas correctement. Réessayez plus tard.", cause)
    class InvalidData(cause: Throwable) : DataException("Réponse du serveur illisible.", cause)
}
