package fr.m2.pokequizz

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import fr.m2.pokequiz.di.initKoin

fun main() {
    initKoin(isDebug = System.getProperty("pokequiz.debug") == "true")
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "PokéQuiz",
        ) {
            App()
        }
    }
}