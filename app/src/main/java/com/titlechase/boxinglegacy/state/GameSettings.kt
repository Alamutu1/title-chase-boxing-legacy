package com.titlechase.boxinglegacy.state

import android.content.Context

/**
 * Every persisted player setting, in one place (SharedPreferences
 * "title_chase_prefs"): music on/off and volume, sound-effects
 * volume (bell, crowd), commentary speed, font size, the
 * first-launch flag, the quick-tutorial flag, the haptics on/off
 * flag, and the coach's one-time tip flags. Defaults are the ones a
 * new player expects: music on, haptics on, Normal speed, Normal
 * font size.
 */
object GameSettings {
    private const val PREFS = "title_chase_prefs"
    private const val KEY_MUSIC_ENABLED = "music_enabled"
    private const val KEY_MUSIC_VOLUME = "music_volume_pct"
    private const val KEY_SOUND_VOLUME = "sound_volume_pct"
    private const val KEY_COMMENTARY_SPEED = "commentary_speed"
    private const val KEY_FONT_SCALE = "font_scale"
    private const val KEY_INTRO_SEEN = "intro_seen"
    private const val KEY_SPLASH_LINE = "splash_line_index"
    private const val KEY_TUTORIAL_SEEN = "tutorial_seen"
    private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
    private const val KEY_COACH_STRATEGY_SEEN = "coach_strategy_seen"
    private const val KEY_COACH_FIGHT_SEEN = "coach_fight_seen"

    /** The splash hype line, rotating each launch so it stays fresh. */
    fun nextSplashLineIndex(context: Context, count: Int): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val index = prefs.getInt(KEY_SPLASH_LINE, 0) % count
        prefs.edit().putInt(KEY_SPLASH_LINE, index + 1).apply()
        return index
    }

    fun isMusicEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_MUSIC_ENABLED, true)

    fun setMusicEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
    }

    /** Music volume 0-100. Default 100. */
    fun musicVolumePct(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_MUSIC_VOLUME, 100).coerceIn(0, 100)

    fun setMusicVolumePct(context: Context, pct: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(KEY_MUSIC_VOLUME, pct.coerceIn(0, 100)).apply()
    }

    /**
     * Sound-effects volume 0-100 (ring bell, crowd noise), separate
     * from the music volume. Default 100. The bell reads this, never
     * the music toggle, so it still rings with music off.
     */
    fun soundVolumePct(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_SOUND_VOLUME, 100).coerceIn(0, 100)

    fun setSoundVolumePct(context: Context, pct: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt(KEY_SOUND_VOLUME, pct.coerceIn(0, 100)).apply()
    }

    fun commentarySpeed(context: Context): CommentarySpeed {
        val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_COMMENTARY_SPEED, CommentarySpeed.NORMAL.name)
        return CommentarySpeed.entries.firstOrNull { it.name == name }
            ?: CommentarySpeed.NORMAL
    }

    fun setCommentarySpeed(context: Context, speed: CommentarySpeed) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_COMMENTARY_SPEED, speed.name).apply()
    }

    /** Font scale multiplier. 1.0 is Normal. */
    fun fontScale(context: Context): Float =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getFloat(KEY_FONT_SCALE, 1.0f)

    fun setFontScale(context: Context, scale: Float) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putFloat(KEY_FONT_SCALE, scale).apply()
    }

    fun hasSeenIntro(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_INTRO_SEEN, false)

    fun setIntroSeen(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_INTRO_SEEN, true).apply()
    }

    /** The 6-card quick tutorial: shown once, after the story intro. */
    fun hasSeenTutorial(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_TUTORIAL_SEEN, false)

    fun setTutorialSeen(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_TUTORIAL_SEEN, true).apply()
    }

    /** Fight haptics (vibration). Default ON; the player can turn it
     * off in Settings, next to the sound controls. */
    fun isHapticsEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_HAPTICS_ENABLED, true)

    fun setHapticsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_HAPTICS_ENABLED, enabled).apply()
    }

    /** The coach's one-time tips on the strategy screen and the
     * live fight screen. Each shows once, then never again. */
    fun hasSeenCoachStrategy(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_COACH_STRATEGY_SEEN, false)

    fun setCoachStrategySeen(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_COACH_STRATEGY_SEEN, true).apply()
    }

    fun hasSeenCoachFight(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_COACH_FIGHT_SEEN, false)

    fun setCoachFightSeen(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_COACH_FIGHT_SEEN, true).apply()
    }
}

/**
 * How fast the fight commentary plays, one line at a time. Normal is
 * 1.4 seconds per line: slow enough to read, fast enough to feel like
 * a fight. The same six speeds are offered in Settings and in the
 * fight itself, and the choice is remembered.
 */
enum class CommentarySpeed(val label: String, val delayMs: Long) {
    FASTEST("Fastest", 300L),
    FASTER("Faster", 700L),
    FAST("Fast", 1000L),
    NORMAL("Normal", 1400L),
    SLOW("Slow", 2200L),
    SLOWEST("Slowest", 3200L)
}

/** The font-size choices offered in Settings. */
enum class FontSizeOption(val label: String, val scale: Float) {
    EXTRA_SMALL("Extra Small", 0.85f),
    SMALL("Small", 0.92f),
    NORMAL("Normal", 1.0f),
    LARGE("Large", 1.12f),
    EXTRA_LARGE("Extra Large", 1.25f);

    companion object {
        fun fromScale(scale: Float): FontSizeOption =
            entries.minByOrNull { kotlin.math.abs(it.scale - scale) } ?: NORMAL
    }
}
