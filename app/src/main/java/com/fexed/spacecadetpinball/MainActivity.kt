package com.fexed.spacecadetpinball

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.activity.viewModels
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.fexed.spacecadetpinball.domain.contract.GameAssets
import com.fexed.spacecadetpinball.domain.contract.GameHost
import com.fexed.spacecadetpinball.domain.contract.GameHostBinder
import com.fexed.spacecadetpinball.ui.game.GameOverlay
import com.fexed.spacecadetpinball.ui.game.GameViewModel
import com.fexed.spacecadetpinball.ui.game.host.GameSurfacePlacer
import com.fexed.spacecadetpinball.ui.settings.SettingsActivity
import com.fexed.spacecadetpinball.ui.theme.PinballTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.libsdl.app.SDLActivity

@AndroidEntryPoint
class MainActivity : SDLActivity(), GameHost {

    @Inject lateinit var hostBinder: GameHostBinder
    @Inject lateinit var gameAssets: GameAssets

    private val viewModel: GameViewModel by viewModels()

    /** Sizes the SDL surface to the playfield the cabinet reserves. */
    private val surfacePlacer by lazy { GameSurfacePlacer(container = mLayout) }
    private var gameStarted = false

    private external fun initNative(dataPath: String)
    private external fun setVolume(volume: Int)
    private external fun putString(id: Int, text: String)
    private external fun checkCheatsUsed(): Boolean
    private external fun getViewportAspect(): Float
    private external fun getBoardFraction(): Float

    override fun getLibraries(): Array<String> = arrayOf("SDL2", "SpaceCadetPinball")

    override fun getMainFunction(): String = "main"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (mBrokenLibraries) return

        if (gameAssets.ensureInstalled().isFailure) {
            Toast.makeText(this, R.string.rankerrortitle, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        initNative(filesDir.absolutePath + "/")
        hostBinder.bind(this)
        gameStarted = true

        WindowCompat.setDecorFitsSystemWindows(window, false)
        mLayout.addView(
            createOverlay(),
            RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT),
        )

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.paused.drop(1).collect(::applyPaused)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!gameStarted) return
        hideSystemBars()
        viewModel.onResume()
        if (viewModel.paused.value) pauseNativeThread()
    }

    override fun onPause() {
        if (gameStarted) viewModel.onPause()
        super.onPause()
    }

    override fun onStop() {
        if (gameStarted) viewModel.onStop()
        super.onStop()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && gameStarted) hideSystemBars()
    }

    override fun onDestroy() {
        hostBinder.unbind(this)
        super.onDestroy()
    }

    private fun createOverlay() = ComposeView(this).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            PinballTheme {
                GameOverlay(
                    viewModel = viewModel,
                    onOpenSettings = { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) },
                    onPlayfieldChanged = surfacePlacer::place,
                )
            }
        }
    }

    private fun hideSystemBars() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun applyVolume(percent: Int) = setVolume(percent)

    override fun applyString(id: Int, text: String) = putString(id, text)

    override fun readCheatsUsed(): Boolean = checkCheatsUsed()

    override fun readViewportAspect(): Float = getViewportAspect()

    override fun readBoardFraction(): Float = getBoardFraction()

    override fun applyPaused(paused: Boolean) {
        if (paused) pauseNativeThread() else resumeNativeThread()
    }
}