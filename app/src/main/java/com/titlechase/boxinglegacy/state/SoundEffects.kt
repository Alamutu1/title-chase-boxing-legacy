package com.titlechase.boxinglegacy.state

import android.content.Context
import android.media.MediaPlayer

/**
 * Ring-bell sound effect (res/raw/bell.ogg, composed in code for this
 * game — no licensed audio, no downloads). One short MediaPlayer, not
 * looping, played at the player's Sound Volume.
 *
 * The bell is a sound effect, NOT music: it does not read the music
 * on/off toggle, so it still rings when music is turned off. It plays
 * loud — base volume 0.9, against music's 0.35 — because a bell has
 * to cut through a fight. Never crashes the game: every call is
 * guarded, and a missing or broken bell file simply means silence.
 */
object SoundEffects {
    private const val BASE_VOLUME = 0.9f
    private var player: MediaPlayer? = null

    /** Rings the bell once. Safe to call often; re-uses one player. */
    fun playBell(context: Context) {
        val app = context.applicationContext
        try {
            val volume = BASE_VOLUME * (GameSettings.soundVolumePct(app) / 100f)
            if (volume <= 0f) return
            val existing = player
            if (existing != null) {
                existing.setVolume(volume, volume)
                if (existing.isPlaying) existing.seekTo(0)
                existing.start()
                return
            }
            // Resolved by NAME, not by R.raw: the bell file is a
            // binary the connector cannot push, so it may not be in
            // the repo yet. If it is missing, id is 0 and the bell
            // simply stays silent — the build still compiles, and
            // the bell starts ringing the moment the file lands.
            val resId = app.resources.getIdentifier(
                "bell", "raw", app.packageName
            )
            if (resId == 0) return
            val media = MediaPlayer.create(app, resId) ?: return
            media.isLooping = false
            media.setVolume(volume, volume)
            media.setOnCompletionListener {
                try {
                    it.release()
                } catch (_: Exception) {
                }
                if (player === it) player = null
            }
            media.start()
            player = media
        } catch (_: Exception) {
            player = null
        }
    }

    /** Releases the player for good. Called from MainActivity.onDestroy. */
    fun release() {
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }
}
