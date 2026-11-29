package fr.m2.pokequizz

import android.app.Application
import fr.m2.pokequiz.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class PokeQuizApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidLogger()
            androidContext(this@PokeQuizApplication)
        }
    }
}
