package fr.m2.pokequiz.data.remote

import fr.m2.pokequizz.domain.DataException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

internal inline fun <T> apiCall(block: () -> T): T =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: DataException) {
        throw e
    } catch (e: ClientRequestException) {
        throw if (e.response.status == HttpStatusCode.NotFound) DataException.NotFound(e) else DataException.Server(e)
    } catch (e: ServerResponseException) {
        throw DataException.Server(e)
    } catch (e: SerializationException) {
        throw DataException.InvalidData(e)
    } catch (e: ContentConvertException) {
        throw DataException.InvalidData(e)
    } catch (e: IOException) {
        throw DataException.Network(e)
    }
