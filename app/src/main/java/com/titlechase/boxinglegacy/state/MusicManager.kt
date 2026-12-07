package com.titlechase.boxinglegacy.state

import android.content.Context
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The original Title Chase theme loop (res/raw/title_chase_theme.ogg,
 * composed in code for this game — no licensed music, no downloads).
 * Loops on the intro, menu and dashboard, and plays quietly under
 * fights. Never crashes the game: every call is guarded, and a missing
 * or broken music file simply means silence.
 *
 * Base volume is deliberately modest (0.35) so the music carries the
 * player along without drowning anything out; the player's own volume
 * setting (Settings > Music Volume) scales it from there. The on/off
 * toggle (intro, dashboard, Settings) is honoured immediately: off
 * stops the music at once, on resumes it.
 */
object MusicManager {
    private const val BASE_VOLUME = 0.35f
    private var player: MediaPlayer? = null
    private var appCtx: Context? = null
    private var swellLevel = 1f
    private var swellJob: Job? = null

    /**
     * Starts the loop if the player has music on. Safe to call often.
     * With swell = true (splash screen) the music begins quietly and
     * swells to full over about two seconds as the name appears.
     */
    fun start(context: Context, swell: Boolean = false) {
        val app = context.applicationContext
        appCtx = app
        if (!GameSettings.isMusicEnabled(app)) return
        swellJob?.cancel()
        swellLevel = if (swell) 0.35f else 1f
        val existing = player
        if (existing != null) {
            applyVolume(app)
            try {
                if (!existing.isPlaying) existing.start()
            } catch (_: Exception) {
            }
            if (swell) beginSwell()
            return
        }
        try {
            // Resolved by NAME, not by R.raw: the theme file is a
            // binary the connector cannot push, so it may not be in
            // the repo yet. If it is missing, id is 0 and the game
            // simply stays silent — the build still compiles, and
            // the music starts working the moment the file lands.
            val resId = app.resources.getIdentifier(
                "title_chase_theme", "raw", app.packageName
            )
            if (resId == 0) return
            val media = MediaPlayer.create(app, resId) ?: return
            media.isLooping = true
            media.setVolume(volumeFor(app), volumeFor(app))
            media.start()
            player = media
            if (swell) beginSwell()
        } catch (_: Exception) {
            player = null
        }
    }

    /** The splash swell: quiet at first, full volume in ~2 seconds. */
    private fun beginSwell() {
        swellJob?.cancel()
        swellJob = CoroutineScope(Dispatchers.Main).launch {
            var level = 0.35f
            while (level < 1f) {
                delay(150)
                level = (level + 0.08f).coerceAtMost(1f)
                swellLevel = level
                try {
                    val ctx = appCtx ?: break
                    val volume = volumeFor(ctx)
                    player?.setVolume(volume, volume)
                } catch (_: Exception) {
                    break
                }
            }
            swellLevel = 1f
        }
    }

    /** Stops the music at once. Called when the player turns music off. */
    fun stop() {
        swellJob?.cancel()
        swellLevel = 1f
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        releasePlayer()
    }

    /** Pauses when the app goes to the background. */
    fun pause() {
        try {
            if (player?.isPlaying == true) player?.pause()
        } catch (_: Exception) {
        }
    }

    /** Picks the music back up when the app returns, if music is on. */
    fun resume(context: Context) {
        start(context)
    }

    /** Re-reads the player's volume setting and applies it live. */
    fun applyVolume(context: Context) {
        val volume = volumeFor(context.applicationContext)
        try {
            player?.setVolume(volume, volume)
        } catch (_: Exception) {
        }
    }

    private fun volumeFor(context: Context): Float =
        BASE_VOLUME * swellLevel *
            (GameSettings.musicVolumePct(context) / 100f)

    private fun releasePlayer() {
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }

    /** Releases the player for good. Called from MainActivity.onDestroy. */
    fun release() {
        swellJob?.cancel()
        releasePlayer()
    }
}
