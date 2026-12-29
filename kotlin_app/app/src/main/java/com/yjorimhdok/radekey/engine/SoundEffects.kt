package com.yjorimhdok.radekey.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.yjorimhdok.radekey.model.SoundPreset
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Low-latency Android keyboard sound & haptic feedback engine (1:1 parity with src/utils/soundEffects.ts).
 *
 * Uses SoundPool backed by pre-synthesized 44.1 kHz mono PCM16 WAV files in cacheDir routed through
 * USAGE_MEDIA / CONTENT_TYPE_SONIFICATION so sounds play reliably at <5ms latency (even when system
 * touch sounds are disabled or the phone is in vibrate mode, matching the Web app's Media-volume behavior)
 * without allocating/destroying AudioTrack instances on every keystroke.
 */
object SoundEffects {

    enum class KeyFeedbackKind { CHAR, SPACE, BACKSPACE, ENTER, FN }

    private const val SAMPLE_RATE = 44100
    private const val CACHE_VERSION = "v2"

    private val lock = Any()
    private val worker = Executors.newSingleThreadExecutor { r ->
        Thread(r, "radekey-sfx").apply { isDaemon = true }
    }

    @Volatile
    private var soundPool: SoundPool? = null

    @Volatile
    private var initialized = false

    @Volatile
    private var initializing = false

    private val soundIds = ConcurrentHashMap<String, Int>()
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()
    private val pendingPlayBySoundId = ConcurrentHashMap<Int, Float>()
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()

    private fun keyFor(preset: SoundPreset, kind: KeyFeedbackKind): String =
        "${preset.wireId}_${kind.name.lowercase()}"

    /**
     * Pre-warms SoundPool and synthesizes all keystroke sounds once on a background thread
     * so even the very first tap plays with zero delay.
     */
    fun warmUp(context: Context) {
        val appCtx = context.applicationContext
        synchronized(lock) {
            if (initialized || initializing) return
            initializing = true
        }
        worker.execute {
            ensureInitialized(appCtx)
        }
    }

    fun playKeyFeedback(
        context: Context,
        kind: KeyFeedbackKind,
        preset: SoundPreset,
        vibrate: Boolean
    ) {
        val appCtx = context.applicationContext
        if (vibrate) {
            triggerVibration(appCtx, kind)
        }
        if (preset == SoundPreset.OFF) return

        val key = keyFor(preset, kind)
        val pool = soundPool
        val sid = soundIds[key]
        val volume = when (kind) {
            KeyFeedbackKind.SPACE -> 0.95f
            KeyFeedbackKind.ENTER -> 0.92f
            KeyFeedbackKind.BACKSPACE -> 0.86f
            KeyFeedbackKind.FN -> 0.80f
            KeyFeedbackKind.CHAR -> 0.90f
        }

        if (pool != null && sid != null && sid in loadedIds) {
            val streamId = pool.play(sid, volume, volume, 1, 0, 1.0f)
            if (streamId != 0) return
        }

        // First tap before warmup finishes (or fallback if SoundPool failed)
        worker.execute {
            try {
                ensureInitialized(appCtx)
                val readyPool = soundPool
                val readySid = soundIds[key]
                if (readyPool != null && readySid != null) {
                    if (readySid in loadedIds) {
                        val streamId = readyPool.play(readySid, volume, volume, 1, 0, 1.0f)
                        if (streamId != 0) return@execute
                    } else {
                        // Play automatically the instant SoundPool finishes loading this sample
                        pendingPlayBySoundId[readySid] = volume
                        return@execute
                    }
                }
                // Safe AudioTrack fallback (routed through USAGE_MEDIA with full playback wait)
                val samples = pcmCache.getOrPut(key) { buildSamples(preset, kind) }
                playViaAudioTrackFallback(samples, volume)
            } catch (_: Exception) {
                // Ignore audio errors on restricted devices
            }
        }
    }

    private fun ensureInitialized(appCtx: Context) {
        synchronized(lock) {
            if (initialized) return
            try {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()

                val pool = SoundPool.Builder()
                    .setMaxStreams(6)
                    .setAudioAttributes(attrs)
                    .build()

                pool.setOnLoadCompleteListener { sp, sampleId, status ->
                    if (status == 0) {
                        loadedIds.add(sampleId)
                        val pendingVol = pendingPlayBySoundId.remove(sampleId)
                        if (pendingVol != null) {
                            sp.play(sampleId, pendingVol, pendingVol, 1, 0, 1.0f)
                        }
                    } else {
                        pendingPlayBySoundId.remove(sampleId)
                    }
                }

                soundPool = pool
                val dir = File(appCtx.cacheDir, "radekey_sfx_$CACHE_VERSION").apply { mkdirs() }

                val presets = listOf(SoundPreset.SOFT, SoundPreset.MECHANICAL)
                for (preset in presets) {
                    for (kind in KeyFeedbackKind.entries) {
                        val key = keyFor(preset, kind)
                        val wavFile = File(dir, "$key.wav")
                        if (!wavFile.exists() || wavFile.length() <= 44L) {
                            val samples = pcmCache.getOrPut(key) { buildSamples(preset, kind) }
                            writeWavFile(wavFile, samples, SAMPLE_RATE)
                        }
                        val loadedId = pool.load(wavFile.absolutePath, 1)
                        if (loadedId != 0) {
                            soundIds[key] = loadedId
                        }
                    }
                }
                initialized = true
            } catch (_: Exception) {
                soundPool = null
            } finally {
                initializing = false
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
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Ignore vibration blocks
        }
    }

    private fun buildSamples(preset: SoundPreset, kind: KeyFeedbackKind): ShortArray =
        if (preset == SoundPreset.SOFT) buildSoftPop(kind) else buildMechanicalThock(kind)

    private fun buildSoftPop(kind: KeyFeedbackKind): ShortArray {
        val activeDurationSec = 0.044
        val totalDurationSec = 0.064 // brief zero-padded tail prevents abrupt truncation
        val activeCount = (SAMPLE_RATE * activeDurationSec).toInt()
        val totalCount = (SAMPLE_RATE * totalDurationSec).toInt()
        val samples = ShortArray(totalCount)

        val startFreq = when (kind) {
            KeyFeedbackKind.SPACE -> 255.0
            KeyFeedbackKind.BACKSPACE -> 210.0
            KeyFeedbackKind.ENTER -> 305.0
            KeyFeedbackKind.FN -> 275.0
            KeyFeedbackKind.CHAR -> 340.0
        }
        val endFreq = when (kind) {
            KeyFeedbackKind.SPACE -> 115.0
            KeyFeedbackKind.BACKSPACE -> 125.0
            else -> 145.0
        }
        val attackSamples = (SAMPLE_RATE * 0.0018).toInt().coerceAtLeast(1)

        var phase = 0.0
        for (i in 0 until activeCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val freqFrac = (t / 0.036).coerceIn(0.0, 1.0)
            val freq = startFreq * (endFreq / startFreq).pow(freqFrac)
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val decay = 0.001.pow((t / activeDurationSec).coerceIn(0.0, 1.0))
            // Subtle 2nd harmonic adds crisp presence on small phone speakers
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val wave = sin(phase) * 0.85 + sin(phase * 2.0) * 0.15
            val amp = wave * attack * decay * 0.68
            samples[i] = (amp * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return samples
    }

    private fun buildMechanicalThock(kind: KeyFeedbackKind): ShortArray {
        val activeDurationSec = 0.048
        val totalDurationSec = 0.068
        val activeCount = (SAMPLE_RATE * activeDurationSec).toInt()
        val totalCount = (SAMPLE_RATE * totalDurationSec).toInt()
        val samples = ShortArray(totalCount)

        val centerFreq = when (kind) {
            KeyFeedbackKind.SPACE -> 900.0
            KeyFeedbackKind.BACKSPACE -> 1100.0
            KeyFeedbackKind.ENTER -> 1300.0
            else -> 1850.0
        }
        val q = 1.6
        val noiseGain = if (kind == KeyFeedbackKind.SPACE) 1.15 else 0.95
        val thumpStart = if (kind == KeyFeedbackKind.SPACE) 150.0 else 200.0

        // RBJ Audio EQ Cookbook biquad bandpass coefficients
        val omega = 2.0 * PI * centerFreq / SAMPLE_RATE
        val sn = sin(omega)
        val cs = cos(omega)
        val alpha = sn / (2.0 * q)
        val a0 = 1.0 + alpha
        val b0 = alpha / a0
        val b2 = -alpha / a0
        val a1 = (-2.0 * cs) / a0
        val a2 = (1.0 - alpha) / a0

        var x1 = 0.0
        var x2 = 0.0
        var y1 = 0.0
        var y2 = 0.0

        val attackSamples = (SAMPLE_RATE * 0.0012).toInt().coerceAtLeast(1)
        val rng = Random(kind.ordinal * 7919 + 42)
        var phase = 0.0

        for (i in 0 until activeCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val rawNoise = if (t < 0.032) {
                val nEnv = exp(-t / (0.032 * 0.24))
                (rng.nextDouble() * 2.0 - 1.0) * nEnv
            } else 0.0

            val filtered = b0 * rawNoise + b2 * x2 - a1 * y1 - a2 * y2
            x2 = x1
            x1 = rawNoise
            y2 = y1
            y1 = filtered

            val freqFrac = (t / 0.038).coerceIn(0.0, 1.0)
            val freq = thumpStart * (62.0 / thumpStart).pow(freqFrac)
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val thumpEnv = 0.001.pow((t / 0.044).coerceIn(0.0, 1.0)) * attack
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val tri = (2.0 / PI) * asin(sin(phase)) * thumpEnv * 0.58

            val mixed = tanh((filtered * noiseGain + tri) * 1.15) * 0.78
            samples[i] = (mixed * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        return samples
    }

    private fun writeWavFile(file: File, samples: ShortArray, sampleRate: Int) {
        val dataSize = samples.size * 2
        val headerSize = 44
        val buf = ByteBuffer.allocate(headerSize + dataSize).order(ByteOrder.LITTLE_ENDIAN)

        // RIFF chunk descriptor
        buf.put("RIFF".toByteArray(Charsets.US_ASCII))
        buf.putInt(36 + dataSize)
        buf.put("WAVE".toByteArray(Charsets.US_ASCII))

        // fmt sub-chunk
        buf.put("fmt ".toByteArray(Charsets.US_ASCII))
        buf.putInt(16) // PCM sub-chunk size
        buf.putShort(1) // AudioFormat = PCM
        buf.putShort(1) // NumChannels = Mono
        buf.putInt(sampleRate)
        buf.putInt(sampleRate * 2) // ByteRate = SampleRate * NumChannels * BitsPerSample/8
        buf.putShort(2) // BlockAlign
        buf.putShort(16) // BitsPerSample

        // data sub-chunk
        buf.put("data".toByteArray(Charsets.US_ASCII))
        buf.putInt(dataSize)
        for (s in samples) buf.putShort(s)

        FileOutputStream(file).use { out ->
            out.write(buf.array())
            out.flush()
        }
    }

    private fun playViaAudioTrackFallback(samples: ShortArray, volume: Float) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(samples.size * 2)
        val bufferSize = maxOf(minBuf, samples.size * 2)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        if (track.state != AudioTrack.STATE_INITIALIZED) {
            track.release()
            return
        }
        track.setVolume(volume)
        track.write(samples, 0, samples.size)
        track.play()
        // Wait generously so AudioFlinger finishes routing & draining samples before releasing
        Thread.sleep(180L)
        track.stop()
        track.release()
    }
}
