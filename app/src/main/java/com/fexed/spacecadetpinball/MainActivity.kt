package com.fexed.spacecadetpinball

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.Toast
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.fexed.spacecadetpinball.data.local.AssetInstaller
import com.fexed.spacecadetpinball.data.nativebridge.NativeGameSession
import com.fexed.spacecadetpinball.domain.contract.GameHost
import com.fexed.spacecadetpinball.ui.game.GameOverlay
import com.fexed.spacecadetpinball.ui.game.GameViewModel
import com.fexed.spacecadetpinball.ui.settings.SettingsActivity
import com.fexed.spacecadetpinball.ui.theme.PinballTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.drop
import android.view.SurfaceView
import kotlinx.coroutines.launch
import org.libsdl.app.SDLActivity


@AndroidEntryPoint
class MainActivity : SDLActivity(), GameHost {

    @Inject lateinit var session: NativeGameSession
    @Inject lateinit var assetInstaller: AssetInstaller

    private val viewModel: GameViewModel by viewModels()
    private var gameStarted = false

    private external fun initNative(dataPath: String)
    private external fun setVolume(volume: Int)
    private external fun putString(id: Int, text: String)
    private external fun checkCheatsUsed(): Boolean
    private external fun getViewportAspect(): Float

    override fun getLibraries(): Array<String> = arrayOf("SDL2", "SpaceCadetPinball")

    override fun getMainFunction(): String = "main"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (mBrokenLibraries) return

        if (assetInstaller.install().isFailure) {
            Toast.makeText(this, R.string.rankerrortitle, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        initNative(filesDir.absolutePath + "/")
        session.bind(this)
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
        session.unbind(this)
        super.onDestroy()
    }

    private fun createOverlay() = ComposeView(this).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            PinballTheme {
                GameOverlay(
                    viewModel = viewModel,
                    onOpenSettings = { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) },
                    onPlayfieldChanged = ::placeSurface,
                )
            }
        }
    }


    private fun placeSurface(playfield: Rect) {
        // SDL adds its rendering surface as the first child of mLayout.
        // Access it through ViewGroup to avoid referencing package-private SDLSurface.
        val surface = mLayout?.getChildAt(0) as? SurfaceView ?: return

        val width = if (playfield.isEmpty) {
            ViewGroup.LayoutParams.MATCH_PARENT
        } else {
            playfield.width.roundToInt()
        }

        val height = if (playfield.isEmpty) {
            ViewGroup.LayoutParams.MATCH_PARENT
        } else {
            playfield.height.roundToInt()
        }

        val left = if (playfield.isEmpty) 0 else playfield.left.roundToInt()
        val top = if (playfield.isEmpty) 0 else playfield.top.roundToInt()

        val current = surface.layoutParams as? RelativeLayout.LayoutParams

        if (
            current != null &&
            current.width == width &&
            current.height == height &&
            current.leftMargin == left &&
            current.topMargin == top
        ) {
            return
        }

        surface.layoutParams = RelativeLayout.LayoutParams(width, height).apply {
            leftMargin = left
            topMargin = top
        }
    }

/*    private fun placeSurface(playfield: Rect) {
        val surface = mSurface ?: return
        val width = if (playfield.isEmpty) ViewGroup.LayoutParams.MATCH_PARENT else playfield.width.roundToInt()
        val height = if (playfield.isEmpty) ViewGroup.LayoutParams.MATCH_PARENT else playfield.height.roundToInt()
        val left = if (playfield.isEmpty) 0 else playfield.left.roundToInt()
        val top = if (playfield.isEmpty) 0 else playfield.top.roundToInt()

        val current = surface.layoutParams as? RelativeLayout.LayoutParams
        if (current != null && current.width == width && current.height == height &&
            current.leftMargin == left && current.topMargin == top
        ) {
            return
        }
        surface.layoutParams = RelativeLayout.LayoutParams(width, height).apply {
            leftMargin = left
            topMargin = top
        }
    }*/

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

    override fun applyPaused(paused: Boolean) {
        if (paused) pauseNativeThread() else resumeNativeThread()
    }
}