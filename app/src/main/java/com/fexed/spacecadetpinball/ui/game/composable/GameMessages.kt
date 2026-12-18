package com.fexed.spacecadetpinball.ui.game.composable

import android.content.res.Resources
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.ui.game.model.GameMessage
import kotlinx.coroutines.flow.Flow

/** Shows one-shot game messages as toasts, with texts resolved from the current configuration. */
@Composable
internal fun GameMessages(messages: Flow<GameMessage>) {
    val context = LocalContext.current
    val resources by rememberUpdatedState(LocalResources.current)

    LaunchedEffect(messages) {
        messages.collect { message ->
            val (text, length) = resources.describe(message)
            Toast.makeText(context, text, length).show()
        }
    }
}

private fun Resources.describe(message: GameMessage): Pair<String, Int> = when (message) {
    is GameMessage.NewHighScore -> getString(R.string.newhighscore, message.score) to Toast.LENGTH_LONG
    is GameMessage.ScoreUploaded -> getString(R.string.scoreupload_ok, message.username) to Toast.LENGTH_SHORT
    GameMessage.PlungerHint -> getString(R.string.plungerhint) to Toast.LENGTH_LONG
    GameMessage.RestartPrompt -> getString(R.string.restartprompt) to Toast.LENGTH_SHORT
}
