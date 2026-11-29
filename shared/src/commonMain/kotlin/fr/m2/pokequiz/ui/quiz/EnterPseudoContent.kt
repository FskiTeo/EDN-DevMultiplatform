package fr.m2.pokequiz.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import fr.m2.pokequiz.resources.Res
import fr.m2.pokequiz.resources.points
import fr.m2.pokequiz.resources.pseudo_label
import fr.m2.pokequiz.resources.pseudo_save
import fr.m2.pokequiz.resources.pseudo_title
import fr.m2.pokequiz.resources.total_time
import fr.m2.pokequiz.ui.formatDuration
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration

@Composable
fun EnterPseudoContent(
    totalPoints: Int,
    totalTime: Duration,
    pseudo: String,
    error: String?,
    onPseudoChange: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(Res.string.pseudo_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = pluralStringResource(Res.plurals.points, totalPoints, totalPoints),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(Res.string.total_time, formatDuration(totalTime)),
            style = MaterialTheme.typography.titleMedium,
        )
        OutlinedTextField(
            value = pseudo,
            onValueChange = onPseudoChange,
            label = { Text(stringResource(Res.string.pseudo_label)) },
            singleLine = true,
            isError = error != null,
            supportingText = null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onSave() }),
            modifier = Modifier.widthIn(max = 400.dp).fillMaxWidth().testTag("pseudo_input"),
        )
        Button(
            onClick = onSave,
            enabled = pseudo.isNotBlank(),
            modifier = Modifier.testTag("pseudo_save"),
        ) {
            Text(stringResource(Res.string.pseudo_save))
        }
    }
}
