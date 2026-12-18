package com.fexed.spacecadetpinball.ui.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.ui.base.Arcade
import com.fexed.spacecadetpinball.ui.base.ArcadeMono
import com.fexed.spacecadetpinball.ui.base.ArcadeScreen
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeButton
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeText
import com.fexed.spacecadetpinball.ui.leaderboard.model.RankedPlayer
import com.fexed.spacecadetpinball.ui.leaderboard.uistate.LeaderboardUiState
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SCORE_DIGITS = 9
private const val BLINK_MS = 500L

@Composable
fun LeaderboardScreen(
    onBack: () -> Unit,
    viewModel: LeaderboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val title = if (viewModel.isCheatBoard) R.string.cheatleaderboard else R.string.leaderboard

    ArcadeScreen(title = stringResource(title), onBack = onBack, scrollable = false) {
        when (val current = state) {
            LeaderboardUiState.Loading -> LoadingText()
            is LeaderboardUiState.Failed -> ErrorDialog(message = current.message, onDismiss = onBack)
            is LeaderboardUiState.Loaded -> Ranking(state = current, accent = if (viewModel.isCheatBoard) Arcade.Amber else Arcade.Cyan)
        }
    }
}

@Composable
private fun LoadingText() {
    var on by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(BLINK_MS)
            on = !on
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ArcadeText(
            text = stringResource(R.string.loading).uppercase(),
            color = Arcade.Cyan.copy(alpha = if (on) 1f else 0.25f),
            size = 20.sp,
            bold = true,
            glow = true,
        )
    }
}

@Composable
private fun ErrorDialog(message: String?, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Arcade.Panel,
        titleContentColor = Arcade.Red,
        textContentColor = Arcade.Text,
        title = { ArcadeText(text = stringResource(R.string.rankerrortitle).uppercase(), color = Arcade.Red, bold = true, glow = true) },
        text = { ArcadeText(text = stringResource(R.string.rankerrormsg, message ?: stringResource(R.string.rankerrorretry))) },
        confirmButton = {
            TextButton(onClick = onDismiss) { ArcadeText(text = stringResource(android.R.string.ok).uppercase(), color = Arcade.Cyan, bold = true) }
        },
    )
}

@Composable
private fun Ranking(state: LeaderboardUiState.Loaded, accent: androidx.compose.ui.graphics.Color) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ArcadeText(
            text = stringResource(R.string.current_position, state.currentUserRank?.toString() ?: "-"),
            color = accent,
            size = 15.sp,
            bold = true,
            glow = true,
        )
        ArcadeText(
            text = stringResource(R.string.onlyhigherthan, state.players.size, state.totalPlayers),
            color = Arcade.TextDim,
            size = 11.sp,
        )
        state.currentUserIndex?.let { index ->
            ArcadeButton(
                text = stringResource(R.string.gotopage),
                onClick = { scope.launch { listState.animateScrollToItem(index) } },
                accent = Arcade.Magenta,
            )
        }
        LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            items(items = state.players, key = { it.entry.uid }) { player ->
                ScoreRow(player = player, date = dateFormat.format(Date(player.entry.lastUploadedMillis)), accent = accent)
            }
        }
    }
}

@Composable
private fun ScoreRow(player: RankedPlayer, date: String, accent: androidx.compose.ui.graphics.Color) {
    val medal = when (player.rank) {
        1 -> Arcade.Amber
        2 -> Arcade.Text
        3 -> Arcade.Red
        else -> Arcade.TextDim
    }
    val shape = RoundedCornerShape(6.dp)
    val frame = if (player.isCurrentUser) Modifier.border(2.dp, Arcade.Magenta, shape) else Modifier.border(1.dp, Arcade.PanelEdge, shape)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Arcade.Void.copy(alpha = 0.7f), shape)
            .then(frame)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ArcadeText(
            text = player.rank.toString().padStart(3, '0'),
            color = medal,
            size = 18.sp,
            bold = true,
            glow = player.rank <= 3,
            modifier = Modifier.width(52.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            ArcadeText(text = player.entry.username, color = if (player.isCurrentUser) Arcade.Magenta else Arcade.Text, size = 15.sp, bold = true, maxLines = 1)
            ArcadeText(text = date, color = Arcade.TextDim, size = 10.sp, maxLines = 1)
        }
        ArcadeText(
            text = player.score.toString().padStart(SCORE_DIGITS, '0'),
            color = accent,
            size = 15.sp,
            bold = true,
            fontFamily = ArcadeMono,
            textAlign = TextAlign.End,
            maxLines = 1,
        )
    }
}
