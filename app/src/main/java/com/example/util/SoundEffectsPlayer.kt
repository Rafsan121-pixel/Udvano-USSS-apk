package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

enum class AppSoundEffect {
    ERROR,
    SUCCESS,
    CHAT_POP,
}

interface SoundEffectsPlayer {
    fun play(effect: AppSoundEffect, enabled: Boolean)
}

object NoopSoundEffectsPlayer : SoundEffectsPlayer {
    override fun play(effect: AppSoundEffect, enabled: Boolean) = Unit
}

@Immutable
data class UiSoundDispatcher(
    val enabled: Boolean,
    private val player: SoundEffectsPlayer,
) {
    fun playError() = player.play(AppSoundEffect.ERROR, enabled)
    fun playSuccess() = player.play(AppSoundEffect.SUCCESS, enabled)
    fun playChatChime() = player.play(AppSoundEffect.CHAT_POP, enabled)
}

val LocalSoundEffects = staticCompositionLocalOf {
    UiSoundDispatcher(enabled = true, player = NoopSoundEffectsPlayer)
}

/**
 * Lightweight, non-intrusive PCM synthesizer for UI sound feedback.
 * Respects device silent/vibrate modes, avoids crashing if audio hardware is unavailable,
 * and skips AudioTrack calls under Robolectric test environments.
 */
class AndroidSoundEffectsPlayer(
    context: Context,
) : SoundEffectsPlayer {

    private val appContext = context.applicationContext
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "udvabon-sound-fx").apply { isDaemon = true }
    }

    private val errorSamples: ShortArray by lazy { buildErrorSamples() }
    private val successSamples: ShortArray by lazy { buildSuccessSamples() }
    private val chatPopSamples: ShortArray by lazy { buildChatPopSamples() }

    override fun play(effect: AppSoundEffect, enabled: Boolean) {
        if (!enabled) return
        if (isTestRuntime()) return
        if (!isDeviceAudible()) return

        executor.execute {
            runCatching {
                val samples = when (effect) {
                    AppSoundEffect.ERROR -> errorSamples
                    AppSoundEffect.SUCCESS -> successSamples
                    AppSoundEffect.CHAT_POP -> chatPopSamples
                }
                playPcm(samples)
            }
        }
    }

    private fun isTestRuntime(): Boolean {
        return Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }

    private fun isDeviceAudible(): Boolean {
        return runCatching {
            val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                ?: return false
            if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                return false
            }
            val notifVol = audioManager.getStreamVolume(AudioManager.STREAM_NOTIFICATION)
            val musicVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            notifVol > 0 || musicVol > 0
        }.getOrDefault(false)
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        val byteBufferSize = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        if (minBuf <= 0) return

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val audioFormat = AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()

        val track = AudioTrack.Builder()
            .setAudioAttributes(audioAttributes)
            .setAudioFormat(audioFormat)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(maxOf(byteBufferSize, minBuf))
            .build()

        try {
            if (track.state != AudioTrack.STATE_INITIALIZED) return
            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L / SAMPLE_RATE) + 40L
            Thread.sleep(durationMs)
        } finally {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.release()
            }
        }
    }

    companion object {
        private const val SAMPLE_RATE = 44100

        /**
         * Crisp PC-style descending double-tone validation alert (~220ms total).
         */
        private fun buildErrorSamples(): ShortArray {
            val tone1 = renderTone(freqHz = 440.0, durationMs = 75, volume = 0.28, warmHarmonics = true)
            val gap = ShortArray((SAMPLE_RATE * 0.030).toInt())
            val tone2 = renderTone(freqHz = 311.13, durationMs = 115, volume = 0.30, warmHarmonics = true)
            return tone1 + gap + tone2
        }

        /**
         * Soft positive two-note confirmation chime (~270ms total).
         */
        private fun buildSuccessSamples(): ShortArray {
            val note1 = renderChime(freqHz = 587.33, durationMs = 95, volume = 0.24)
            val gap = ShortArray((SAMPLE_RATE * 0.018).toInt())
            val note2 = renderChime(freqHz = 880.00, durationMs = 165, volume = 0.26)
            return note1 + gap + note2
        }

        /**
         * Gentle rising bubble pop/chime for incoming chat messages & notices (~95ms).
         */
        private fun buildChatPopSamples(): ShortArray {
            val count = (SAMPLE_RATE * 95) / 1000
            val out = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val freq = 640.0 + (340.0 * t)
                phase += (2.0 * PI * freq) / SAMPLE_RATE
                val attack = min(1.0, i / (SAMPLE_RATE * 0.008))
                val decay = exp(-5.0 * t)
                val sample = sin(phase) * attack * decay * 0.25
                out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            return out
        }

        private fun renderTone(
            freqHz: Double,
            durationMs: Int,
            volume: Double,
            warmHarmonics: Boolean,
        ): ShortArray {
            val count = (SAMPLE_RATE * durationMs) / 1000
            val out = ShortArray(count)
            val fadeSamples = (SAMPLE_RATE * 0.008).coerceAtLeast(1.0)
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val base = sin(2.0 * PI * freqHz * t)
                val wave = if (warmHarmonics) {
                    0.78 * base + 0.16 * sin(2.0 * PI * freqHz * 2.0 * t) + 0.06 * sin(2.0 * PI * freqHz * 3.0 * t)
                } else {
                    base
                }
                val envIn = min(1.0, i / fadeSamples)
                val envOut = min(1.0, (count - 1 - i) / fadeSamples)
                val decay = exp(-3.2 * (i.toDouble() / count))
                val sample = wave * envIn * envOut * decay * volume
                out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            return out
        }

        private fun renderChime(
            freqHz: Double,
            durationMs: Int,
            volume: Double,
        ): ShortArray {
            val count = (SAMPLE_RATE * durationMs) / 1000
            val out = ShortArray(count)
            val fadeSamples = (SAMPLE_RATE * 0.006).coerceAtLeast(1.0)
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val wave = 0.85 * sin(2.0 * PI * freqHz * t) + 0.15 * sin(2.0 * PI * freqHz * 2.0 * t)
                val envIn = min(1.0, i / fadeSamples)
                val decay = exp(-4.8 * (i.toDouble() / count))
                val sample = wave * envIn * decay * volume
                out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            return out
        }
    }
}
