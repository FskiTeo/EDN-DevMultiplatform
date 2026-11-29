package fr.m2.pokequiz.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.RoomDatabase
import fr.m2.pokequiz.data.local.DATA_STORE_FILE_NAME
import fr.m2.pokequiz.data.local.PokeQuizDatabase
import fr.m2.pokequiz.data.local.createDataStore
import fr.m2.pokequiz.data.local.getDatabaseBuilder
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<HttpClientEngine> { OkHttp.create() }
    single<RoomDatabase.Builder<PokeQuizDatabase>> { getDatabaseBuilder(androidContext()) }
    single<DataStore<Preferences>> {
        val context = androidContext()
        createDataStore { context.filesDir.resolve(DATA_STORE_FILE_NAME).absolutePath }
    }
}
