package com.anilist.wrapper.web

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

object AniListHaptics {
    private const val LIGHT_MS = 28L
    private const val LIGHT_AMP = 240
    private const val NAV_MS = 40L
    private const val NAV_AMP = 255
    private const val MEDIUM_MS = 38L
    private const val MEDIUM_AMP = 255
    private const val STRONG_MS = 50L
    private const val STRONG_AMP = 255

    private val REJECT_TIMINGS = longArrayOf(0, 38, 45, 44)
    private val REJECT_AMPLITUDES = intArrayOf(0, 255, 0, 255)

    @Volatile
    private var cached: Vibrator? = null

    private fun vibrator(context: Context): Vibrator? {
        cached?.let { return it }
        val app = context.applicationContext
        val v: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        cached = v
        return v
    }

    fun play(context: Context, kind: String, fallbackView: View? = null): Boolean {
        val v = vibrator(context)?.takeIf { it.hasVibrator() }
        if (v != null) {
            val ok = runCatching { vibrate(v, kind) }.isSuccess
            if (ok) return true
        }
        if (fallbackView != null) {
            performViewHaptic(fallbackView, kind)
            return true
        }
        return false
    }

    fun performViewHaptic(view: View, kind: String) {
        val effect = when (kind) {
            "confirm", "reject" -> HapticFeedbackConstants.LONG_PRESS
            else -> HapticFeedbackConstants.VIRTUAL_KEY
        }
        @Suppress("DEPRECATION")
        view.performHapticFeedback(effect, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
    }

    private fun vibrate(v: Vibrator, kind: String) {
        runCatching { v.cancel() }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            @Suppress("DEPRECATION")
            v.vibrate(
                when (kind) {
                    "tick" -> LIGHT_MS
                    "nav" -> NAV_MS
                    "confirm", "reject" -> STRONG_MS
                    else -> MEDIUM_MS
                },
            )
            return
        }

        val effect = buildEffect(v, kind)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val attrs = VibrationAttributes.Builder()
                .setUsage(VibrationAttributes.USAGE_TOUCH)
                .build()
            v.vibrate(effect, attrs)
        } else {
            @Suppress("DEPRECATION")
            val attrs = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .build()
            @Suppress("DEPRECATION")
            v.vibrate(effect, attrs)
        }
    }

    private fun buildEffect(v: Vibrator, kind: String): VibrationEffect {
        val hasAmp = v.hasAmplitudeControl()
        return when (kind) {
            "tick" -> pulse(LIGHT_MS, LIGHT_AMP, hasAmp)
            "nav" -> pulse(NAV_MS, NAV_AMP, hasAmp)
            "confirm" -> pulse(STRONG_MS, STRONG_AMP, hasAmp)
            "reject" -> if (hasAmp) {
                VibrationEffect.createWaveform(REJECT_TIMINGS, REJECT_AMPLITUDES, -1)
            } else {
                VibrationEffect.createWaveform(REJECT_TIMINGS, -1)
            }
            else -> pulse(MEDIUM_MS, MEDIUM_AMP, hasAmp)
        }
    }

    private fun pulse(ms: Long, amplitude: Int, hasAmplitudeControl: Boolean): VibrationEffect =
        VibrationEffect.createOneShot(
            ms,
            if (hasAmplitudeControl) amplitude else VibrationEffect.DEFAULT_AMPLITUDE,
        )
}
