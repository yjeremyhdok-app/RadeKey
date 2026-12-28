package com.yjorimhdok.radekey.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.yjorimhdok.radekey.model.SoundPreset
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * 1:1 port of src/utils/soundEffects.ts using Android Vibrator & AudioTrack synthesis.
 */
object SoundEffects {

    enum class KeyFeedbackKind { CHAR, SPACE, BACKSPACE, ENTER, FN }

    fun playKeyFeedback(
        context: Context,
        kind: KeyFeedbackKind,
        preset: SoundPreset,
        vibrate: Boolean
    ) {
        if (vibrate) {
            triggerVibration(context, kind)
        }
        if (preset == SoundPreset.OFF) return

        thread(start = true, isDaemon = true) {
            try {
                if (preset == SoundPreset.SOFT) {
                    playSoftPop(kind)
                } else {
                    playMechanicalThock(kind)
                }
            } catch (_: Exception) {
                // Ignore audio errors on restricted devices
            }
        }
    }

    private fun triggerVibration(context: Context, kind: KeyFeedbackKind) {
        val durationMs = when (kind) {
            KeyFeedbackKind.BACKSPACE -> 14L
            KeyFeedbackKind.ENTER -> 18L
            else -> 10L
        }
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Ignore vibration blocks
        }
    }

    private fun playSoftPop(kind: KeyFeedbackKind) {
        val sampleRate = 22050
        val count = (sampleRate * 0.04).toInt()
        val samples = ShortArray(count)
        val startFreq = when (kind) {
            KeyFeedbackKind.SPACE -> 240.0
            KeyFeedbackKind.BACKSPACE -> 200.0
            KeyFeedbackKind.ENTER -> 290.0
            KeyFeedbackKind.FN -> 260.0
            KeyFeedbackKind.CHAR -> 320.0
        }
        val endFreq = if (kind == KeyFeedbackKind.SPACE) 120.0 else 140.0

        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val frac = (t / 0.032).coerceIn(0.0, 1.0)
            val freq = startFreq * (endFreq / startFreq).pow(frac)
            val env = 0.065 * (0.001 / 0.065).pow((t / 0.038).coerceIn(0.0, 1.0))
            phase += 2.0 * PI * freq / sampleRate
            samples[i] = (sin(phase) * env * Short.MAX_VALUE * 3.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        writePcm(samples, sampleRate)
    }

    private fun playMechanicalThock(kind: KeyFeedbackKind) {
        val sampleRate = 22050
        val count = (sampleRate * 0.042).toInt()
        val samples = ShortArray(count)
        val noiseGain = if (kind == KeyFeedbackKind.SPACE) 0.14 else 0.11
        val thumpStart = if (kind == KeyFeedbackKind.SPACE) 145.0 else 195.0

        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val noiseEnv = if (t < 0.028) exp(-t / (0.028 * 0.22)) * noiseGain else 0.0
            val noise = (Random.nextDouble() * 2.0 - 1.0) * noiseEnv

            val frac = (t / 0.035).coerceIn(0.0, 1.0)
            val freq = thumpStart * (65.0 / thumpStart).pow(frac)
            val thumpEnv = 0.08 * (0.001 / 0.08).pow((t / 0.04).coerceIn(0.0, 1.0))
            phase += 2.0 * PI * freq / sampleRate
            val tri = (2.0 / PI) * kotlin.math.asin(sin(phase)) * thumpEnv

            samples[i] = ((noise + tri) * Short.MAX_VALUE * 3.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        writePcm(samples, sampleRate)
    }

    private fun writePcm(samples: ShortArray, sampleRate: Int) {
        val bufferSize = samples.size * 2
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        Thread.sleep(60)
        track.release()
    }
}
