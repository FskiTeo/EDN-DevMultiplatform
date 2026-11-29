package fr.m2.pokequiz.di

import androidx.room.RoomDatabase
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify
import kotlin.test.Test
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.TimeSource

class KoinModulesTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun modulesAreComplete() {
        module { includes(dataModule(enableLogging = false), storageModule, viewModelModule) }.verify(
            extraTypes = listOf(
                HttpClientEngine::class,
                HttpClientConfig::class,
                RoomDatabase.Builder::class,
                TimeSource::class,
                Clock::class,
                Duration::class,
                Int::class,
                Long::class,
            ),
        )
    }
}
