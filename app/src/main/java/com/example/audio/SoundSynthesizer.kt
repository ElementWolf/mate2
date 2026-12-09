package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundSynthesizer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var isMuted: Boolean = false

    fun playClick() {
        if (isMuted) return
        scope.launch {
            playToneSequence(
                notes = listOf(ToneSpec(freqStart = 210.0, freqEnd = 130.0, durationMs = 36, gain = 0.25))
            )
        }
    }

    fun playStepSuccess(streak: Int) {
        if (isMuted) return
        // Pentatonic scale climb with streak
        val baseNotes = listOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.50)
        val root = baseNotes[(streak.coerceAtLeast(0)) % baseNotes.size]
        scope.launch {
            playToneSequence(
                notes = listOf(
                    ToneSpec(freqStart = root, freqEnd = root, durationMs = 90, gain = 0.28, harmonic = 0.35),
                    ToneSpec(freqStart = root * 1.25, freqEnd = root * 1.25, durationMs = 150, gain = 0.26, harmonic = 0.30, delayMs = 65)
                )
            )
        }
    }

    fun playComboFanfare() {
        if (isMuted) return
        scope.launch {
            playToneSequence(
                notes = listOf(
                    ToneSpec(freqStart = 523.25, freqEnd = 523.25, durationMs = 110, gain = 0.26, harmonic = 0.3),
                    ToneSpec(freqStart = 659.25, freqEnd = 659.25, durationMs = 110, gain = 0.26, harmonic = 0.3, delayMs = 95),
                    ToneSpec(freqStart = 783.99, freqEnd = 783.99, durationMs = 240, gain = 0.30, harmonic = 0.35, delayMs = 190)
                )
            )
        }
    }

    fun playError() {
        if (isMuted) return
        scope.launch {
            playToneSequence(
                notes = listOf(
                    ToneSpec(freqStart = 175.0, freqEnd = 135.0, durationMs = 155, gain = 0.28, harmonic = 0.15)
                )
            )
        }
    }

    private data class ToneSpec(
        val freqStart: Double,
        val freqEnd: Double,
        val durationMs: Int,
        val gain: Double,
        val harmonic: Double = 0.0,
        val delayMs: Int = 0
    )

    private fun playToneSequence(notes: List<ToneSpec>) {
        try {
            val totalMs = notes.maxOf { it.delayMs + it.durationMs }
            val totalSamples = (sampleRate * totalMs) / 1000
            if (totalSamples <= 0) return

            val mix = DoubleArray(totalSamples)
            for (note in notes) {
                val startSample = (sampleRate * note.delayMs) / 1000
                val count = (sampleRate * note.durationMs) / 1000
                var phase = 0.0
                for (i in 0 until count) {
                    val idx = startSample + i
                    if (idx >= totalSamples) break
                    val t = i.toDouble() / count.toDouble()
                    val freq = note.freqStart + (note.freqEnd - note.freqStart) * t
                    phase += 2.0 * PI * freq / sampleRate
                    val attack = (i / (sampleRate * 0.005)).coerceAtMost(1.0)
                    val decay = exp(-4.8 * t)
                    val wave = sin(phase) + note.harmonic * sin(2.0 * phase)
                    mix[idx] += wave * note.gain * attack * decay
                }
            }

            val pcm = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val clamped = mix[i].coerceIn(-0.95, 0.95)
                pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
            }

            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = maxOf(minBuf, pcm.size * 2)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep(totalMs.toLong() + 40L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Safe fallback on environments without audio hardware (e.g., Robolectric)
        }
    }
}
