package fr.m2.pokequiz.ui

import androidx.compose.runtime.Composable
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.error_invalid_data
import fr.m2.pokequiz.resources.error_loading
import fr.m2.pokequiz.resources.error_network
import fr.m2.pokequiz.resources.error_not_found
import fr.m2.pokequiz.resources.error_server
import fr.m2.pokequizz.domain.DataException
import org.jetbrains.compose.resources.stringResource

enum class UiError { Network, NotFound, Server, InvalidData, Unknown }

fun Throwable.toUiError(): UiError = when (this) {
    is DataException.Network -> UiError.Network
    is DataException.NotFound -> UiError.NotFound
    is DataException.Server -> UiError.Server
    is DataException.InvalidData -> UiError.InvalidData
    else -> UiError.Unknown
}

@Composable
fun UiError.message(): String = stringResource(
    when (this) {
        UiError.Network -> Res.string.error_network
        UiError.NotFound -> Res.string.error_not_found
        UiError.Server -> Res.string.error_server
        UiError.InvalidData -> Res.string.error_invalid_data
        UiError.Unknown -> Res.string.error_loading
    },
)
