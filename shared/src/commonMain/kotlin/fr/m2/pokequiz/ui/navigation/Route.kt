package fr.m2.pokequiz.ui.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclassesOfSealed

@Serializable
sealed interface Route : NavKey {
    @Serializable data object Home : Route
    @Serializable data object Pokedex : Route
    @Serializable data class PokemonDetail(val id: Int) : Route
    @Serializable data object Quiz : Route
    @Serializable data class Leaderboard(val highlightScoreId: Long? = null) : Route
}

@OptIn(ExperimentalSerializationApi::class)
val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclassesOfSealed<Route>()
        }
    }
}
