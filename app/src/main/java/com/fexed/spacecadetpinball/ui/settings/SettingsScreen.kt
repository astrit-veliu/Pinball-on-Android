package com.fexed.spacecadetpinball.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fexed.spacecadetpinball.R
import com.fexed.spacecadetpinball.domain.model.UpdateStatus
import com.fexed.spacecadetpinball.ui.base.ArcadeScreen
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeButton
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeCard
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeRow
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeText
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeTextField
import com.fexed.spacecadetpinball.ui.base.composable.ArcadeVolumeBar
import com.fexed.spacecadetpinball.ui.settings.SettingsConstants.HIGH_SCORE_DIGITS
import com.fexed.spacecadetpinball.ui.settings.composable.ToggleRow
import com.fexed.spacecadetpinball.ui.settings.model.Cheat
import com.fexed.spacecadetpinball.ui.theme.Arcade

@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    onOpenLeaderboard: (cheat: Boolean) -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val update by viewModel.update.collectAsStateWithLifecycle()
    val appInfo = viewModel.appInfo
    val uriHandler = LocalUriHandler.current

    ArcadeScreen(title = stringResource(R.string.Settings), onBack = onClose) {
        ArcadeCard(accent = Arcade.Amber) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArcadeText(text = stringResource(R.string.highscore).uppercase(), color = Arcade.Amber, size = 14.sp, glow = true)
                ArcadeText(
                    text = settings.highScore.toString().padStart(HIGH_SCORE_DIGITS, '0'),
                    color = Arcade.Cyan,
                    size = 24.sp,
                    bold = true,
                    glow = true,
                )
            }
        }

        ArcadeCard {
            ToggleRow (R.string.tiltbuttons, settings.tiltButtons) { enabled -> viewModel.edit { it.copy(tiltButtons = enabled) } }
            ToggleRow(R.string.customfonts, settings.customFonts) { enabled -> viewModel.edit { it.copy(customFonts = enabled) } }
            ToggleRow(R.string.plungerpopup, settings.plungerPopup) { enabled -> viewModel.edit { it.copy(plungerPopup = enabled) } }
            ToggleRow(R.string.remainingballssettings, settings.remainingBallsIndicator) { enabled ->
                viewModel.edit { it.copy(remainingBallsIndicator = enabled) }
            }
            ToggleRow(R.string.fullscreenplunger, settings.fullScreenPlunger, onCheckedChange = viewModel::setFullScreenPlunger)
        }

        ArcadeCard(accent = Arcade.Magenta) {
            ToggleRow(R.string.boardonly, settings.boardOnly, accent = Arcade.Magenta) { enabled -> viewModel.edit { it.copy(boardOnly = enabled) } }
            ToggleRow(R.string.stickytopbar, settings.stickyTopBar, accent = Arcade.Magenta) { enabled -> viewModel.edit { it.copy(stickyTopBar = enabled) } }
            ToggleRow(R.string.showcontroldeck, settings.showControlDeck, accent = Arcade.Magenta) { enabled -> viewModel.edit { it.copy(showControlDeck = enabled) } }
            ToggleRow(R.string.showsidepanel, settings.showSidePanel, accent = Arcade.Magenta) { enabled -> viewModel.edit { it.copy(showSidePanel = enabled) } }
            ToggleRow(R.string.showledborder, settings.showLedBorder, accent = Arcade.Magenta) { enabled -> viewModel.edit { it.copy(showLedBorder = enabled) } }
        }

        ArcadeCard(accent = Arcade.Amber) {
            ToggleRow(R.string.showscore, settings.showScore, accent = Arcade.Amber) { enabled -> viewModel.edit { it.copy(showScore = enabled) } }
            ToggleRow(R.string.showballs, settings.showBalls, accent = Arcade.Amber) { enabled -> viewModel.edit { it.copy(showBalls = enabled) } }
            ToggleRow(R.string.showmission, settings.showMission, accent = Arcade.Amber) { enabled -> viewModel.edit { it.copy(showMission = enabled) } }
        }

        ArcadeCard(accent = Arcade.Green) {
            ToggleRow(R.string.music, settings.musicEnabled, accent = Arcade.Green) { enabled ->
                viewModel.edit { it.copy(musicEnabled = enabled) }
            }
            ArcadeRow(label = stringResource(R.string.volume)) {
                ArcadeText(text = settings.volume.toString().padStart(3, '0'), color = Arcade.Green, size = 16.sp, bold = true, glow = true)
            }
            ArcadeVolumeBar(value = settings.volume, onValueChange = { value -> viewModel.edit { it.copy(volume = value) } })
        }

        ArcadeCard(accent = Arcade.Magenta) {
            ArcadeText(text = stringResource(R.string.username).uppercase(), color = Arcade.Magenta, size = 13.sp, bold = true)
            ArcadeTextField(
                value = settings.playerName,
                onValueChange = { name -> viewModel.edit { it.copy(username = name) } },
                accent = Arcade.Magenta,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ArcadeButton(
                    text = stringResource(R.string.leaderboard),
                    onClick = { onOpenLeaderboard(false) },
                    modifier = Modifier.weight(1f),
                    accent = Arcade.Cyan,
                )
                ArcadeButton(
                    text = stringResource(R.string.cheatleaderboard),
                    onClick = { onOpenLeaderboard(true) },
                    modifier = Modifier.weight(1f),
                    accent = Arcade.Amber,
                )
            }
        }

        ArcadeCard(heading = stringResource(R.string.cheat_title), accent = Arcade.Red) {
            ArcadeText(text = stringResource(R.string.cheat_disclaimer), color = Arcade.TextDim, size = 12.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (settings.cheatsUsed) {
                    Icon(
                        painter = painterResource(R.drawable.warn),
                        contentDescription = null,
                        tint = Arcade.Amber,
                        modifier = Modifier.size(22.dp),
                    )
                }
                ArcadeText(
                    text = stringResource(if (settings.cheatsUsed) R.string.cheat_used else R.string.cheat_notused),
                    color = if (settings.cheatsUsed) Arcade.Amber else Arcade.Green,
                    size = 13.sp,
                    bold = true,
                )
            }
            Cheat.entries.forEach { cheat ->
                ArcadeButton(
                    text = stringResource(cheat.label),
                    onClick = { viewModel.enterCheat(cheat.code) },
                    modifier = Modifier.fillMaxWidth(),
                    accent = Arcade.Red,
                )
            }
        }

        ArcadeCard(heading = stringResource(R.string.infos), accent = Arcade.Cyan) {
            ArcadeRow(label = stringResource(R.string.current_ver)) {
                ArcadeText(text = "${appInfo.versionName} (${appInfo.versionCode})", color = Arcade.Cyan, size = 14.sp, bold = true)
            }
            ArcadeButton(
                text = when (val state = update) {
                    is UpdateStatus.Available -> stringResource(R.string.newversdl, state.tag)
                    UpdateStatus.UpToDate -> stringResource(R.string.nonewvers)
                    UpdateStatus.Unknown -> stringResource(R.string.goto_github)
                },
                onClick = {
                    val target = (update as? UpdateStatus.Available)?.downloadUrl ?: appInfo.releasesPageUrl
                    uriHandler.openUri(target)
                },
                modifier = Modifier.fillMaxWidth(),
                accent = if (update is UpdateStatus.Available) Arcade.Green else Arcade.Cyan,
            )
            ArcadeButton(
                text = stringResource(R.string.goto_googleplay),
                onClick = { uriHandler.openUri(appInfo.developerPageUrl) },
                modifier = Modifier.fillMaxWidth(),
                accent = Arcade.Magenta,
            )
            ArcadeText(text = stringResource(R.string.howtoplay), color = Arcade.Text, size = 13.sp)
            ArcadeText(text = stringResource(R.string.credits), color = Arcade.TextDim, size = 11.sp)
        }
    }
}
