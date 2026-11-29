package fr.m2.pokequiz.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

const val POKEAPI_BASE_URL = "https://tyradex.app/api/v1/"
const val USER_AGENT = "PokeQuiz/1.0 (projet pedagogique M2)"
const val DEFAULT_MAX_RETRIES = 2

val PokeApiJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

fun createHttpClient(
    engine: HttpClientEngine,
    enableLogging: Boolean = true,
    maxRetries: Int = DEFAULT_MAX_RETRIES,
): HttpClient =
    HttpClient(engine) {
        expectSuccess = true

        install(ContentNegotiation) {
            json(PokeApiJson)
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 10_000
            requestTimeoutMillis = 15_000
            socketTimeoutMillis = 15_000
        }

        if (maxRetries > 0) {
            install(HttpRequestRetry) {
                retryOnServerErrors(maxRetries = maxRetries)
                retryOnException(maxRetries = maxRetries, retryOnTimeout = true)
                exponentialDelay()
            }
        }

        defaultRequest {
            url(POKEAPI_BASE_URL)
            header(HttpHeaders.UserAgent, USER_AGENT)
        }

        if (enableLogging) {
            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.INFO
                sanitizeHeader { header -> header == HttpHeaders.Authorization }
            }
        }
    }
