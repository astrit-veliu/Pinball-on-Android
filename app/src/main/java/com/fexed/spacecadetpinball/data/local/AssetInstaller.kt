package com.fexed.spacecadetpinball.data.local

import android.content.Context
import android.content.res.AssetManager
import android.util.Log
import com.fexed.spacecadetpinball.BuildConfig
import com.fexed.spacecadetpinball.domain.contract.GameAssets
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Copies the game data bundled in the APK assets to [Context.getFilesDir], where the native code
 * expects plain files. Runs again whenever the app version changes, so updated assets are never
 * left stale. Each file is written to a temp file first, so an interrupted copy can't leave a
 * truncated data file behind.
 */
@Singleton
class AssetInstaller @Inject constructor(
    @ApplicationContext private val context: Context,
) : GameAssets {
    override fun ensureInstalled(): Result<Unit> = runCatching {
        val targetDir = context.filesDir
        val marker = File(targetDir, INSTALLED_VERSION_FILE)
        if (marker.takeIf { it.exists() }?.readText() == BuildConfig.VERSION_CODE.toString()) return@runCatching

        val assets = context.assets
        for (name in assets.list("").orEmpty()) {
            copyAsset(assets = assets, name = name, targetDir = targetDir)
        }
        marker.writeText(BuildConfig.VERSION_CODE.toString())
    }.onFailure { Log.e(TAG, "Unable to install game assets", it) }

    private fun copyAsset(assets: AssetManager, name: String, targetDir: File) {
        val temp = File(targetDir, "$name.tmp")
        try {
            assets.open(name).use { input -> temp.outputStream().use { output -> input.copyTo(output, BUFFER_SIZE) } }
        } catch (_: java.io.FileNotFoundException) {
            temp.delete()
            return
        }
        val target = File(targetDir, name)
        if (!temp.renameTo(target)) {
            temp.delete()
            error("Unable to write $target")
        }
    }

    private companion object {
        const val TAG = "AssetInstaller"
        const val INSTALLED_VERSION_FILE = ".assets_version"
        const val BUFFER_SIZE = 64 * 1024
    }
}
