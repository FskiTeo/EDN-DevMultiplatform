package fr.m2.pokequizz

import android.app.Application
import android.content.pm.ApplicationInfo
import fr.m2.pokequiz.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class PokeQuizApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        initKoin(isDebug = isDebuggable) {
            androidLogger()
            androidContext(this@PokeQuizApplication)
        }
    }
}
