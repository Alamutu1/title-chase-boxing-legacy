package com.titlechase.boxinglegacy.state

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings

/**
 * Fight haptics: short vibration bursts for the big moments in a
 * fight, so the phone itself reacts when something lands.
 *
 * Every call is guarded: no vibrator, haptics off in Settings, or
 * the system vibration switch off all mean silence, never a crash.
 * The player's own toggle (Settings > Vibration) is the master
 * switch and defaults to ON.
 */
object Haptics {

    /** A heavy punch lands: one short buzz. */
    fun heavyPunch(context: Context) = buzz(context, 60L, 180)

    /** A knockdown: one strong buzz. */
    fun knockdown(context: Context) = buzz(context, 180L, 255)

    /** A knockout: one long buzz. */
    fun knockout(context: Context) = buzz(context, 450L, 255)

    /** The bell: one single buzz. */
    fun bell(context: Context) = buzz(context, 80L, 140)

    private fun buzz(context: Context, millis: Long, amplitude: Int) {
        try {
            val app = context.applicationContext
            if (!GameSettings.isHapticsEnabled(app)) return
            if (!systemVibrationOn(app)) return
            val vibrator = vibrator(app) ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        millis,
                        amplitude.coerceIn(1, 255)
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(millis)
            }
        } catch (_: Exception) {
            // Haptics must never crash the game: silence is fine.
        }
    }

    private fun vibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(
                    Context.VIBRATOR_MANAGER_SERVICE
                ) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * The system vibration switch, where the device exposes one
     * ("vibrate_on"): 1 means vibration is allowed, anything else
     * means the player turned vibration off at the system level.
     * Unknown devices read as on — the app toggle still governs.
     */
    private fun systemVibrationOn(context: Context): Boolean {
        return try {
            Settings.System.getInt(
                context.contentResolver, "vibrate_on", 1
            ) == 1
        } catch (_: Exception) {
            true
        }
    }
}
