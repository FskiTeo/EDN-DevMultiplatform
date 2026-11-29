package fr.m2.pokequiz.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.RoomDatabase
import fr.m2.pokequiz.data.local.DATA_STORE_FILE_NAME
import fr.m2.pokequiz.data.local.PokeQuizDatabase
import fr.m2.pokequiz.data.local.createDataStore
import fr.m2.pokequiz.data.local.documentDirectory
import fr.m2.pokequiz.data.local.getDatabaseBuilder
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<HttpClientEngine> { Darwin.create() }
    single<RoomDatabase.Builder<PokeQuizDatabase>> { getDatabaseBuilder() }
    single<DataStore<Preferences>> {
        createDataStore { documentDirectory() + "/" + DATA_STORE_FILE_NAME }
    }
}

fun initKoinIos() {
    initKoin()
}
