package fr.m2.pokequiz.ui.quiz

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.error_save
import fr.m2.pokequiz.resources.pseudo_error_blank
import fr.m2.pokequiz.resources.pseudo_error_length
import fr.m2.pokequiz.ui.CenteredLoader
import fr.m2.pokequiz.ui.ErrorContent
import fr.m2.pokequiz.ui.message
import org.jetbrains.compose.resources.stringResource

@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onFinished: (Long) -> Unit,
    silhouette: Boolean = false,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val imageUrls by viewModel.imageUrls.collectAsStateWithLifecycle()
    PreloadImages(imageUrls)
    when (val s = state) {
        QuizUiState.Loading -> CenteredLoader()

        is QuizUiState.Question -> QuestionContent(
            index = s.index,
            total = s.total,
            pokemon = s.pokemon,
            input = s.input,
            hint = s.hint,
            elapsed = s.elapsed,
            totalPoints = s.totalPoints,
            onInputChange = viewModel::onInputChange,
            onHint = viewModel::onHint,
            onSubmit = viewModel::onSubmit,
            silhouette = silhouette,
        )

        is QuizUiState.Reveal -> RevealContent(
            result = s.result,
            index = s.index,
            total = s.total,
            totalPoints = s.totalPoints,
            isLast = s.isLast,
            onNext = viewModel::onNext,
        )

        is QuizUiState.EnterPseudo -> EnterPseudoContent(
            totalPoints = s.totalPoints,
            totalTime = s.totalTime,
            pseudo = s.pseudo,
            error = s.error?.let { pseudoErrorMessage(it) },
            onPseudoChange = viewModel::onPseudoChange,
            onSave = viewModel::onSavePseudo,
        )

        is QuizUiState.Saved -> {
            CenteredLoader()
            LaunchedEffect(s.scoreId) { onFinished(s.scoreId) }
        }

        is QuizUiState.Error -> ErrorContent(onRetry = viewModel::restart, message = s.error.message())
    }
}

@Composable
private fun pseudoErrorMessage(error: PseudoError): String = when (error) {
    PseudoError.Blank -> stringResource(Res.string.pseudo_error_blank)
    PseudoError.TooLong -> stringResource(Res.string.pseudo_error_length, QuizViewModel.MAX_PSEUDO_LENGTH)
    PseudoError.SaveFailed -> stringResource(Res.string.error_save)
}

@Composable
private fun PreloadImages(urls: List<String>) {
    val context = LocalPlatformContext.current
    LaunchedEffect(urls) {
        val loader = SingletonImageLoader.get(context)
        urls.forEach { url ->
            loader.enqueue(ImageRequest.Builder(context).data(url).build())
        }
    }
}
