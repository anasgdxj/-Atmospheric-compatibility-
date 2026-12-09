package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight PCM audio synthesizer (zero external audio files).
 * Safely catches audio hardware issues so UI never crashes if audio focus/device is unavailable.
 */
class VibeSoundEngine {

    private val audioDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + audioDispatcher)

    @Volatile
    var isMuted: Boolean = false

    fun playPop() {
        if (isMuted) return
        scope.launch {
            playToneSequence(
                notes = listOf(
                    ToneNote(freqHz = 520.0, durationMs = 45, volume = 0.22f, sweepToHz = 680.0)
                )
            )
        }
    }

    fun playTickWhoosh() {
        if (isMuted) return
        scope.launch {
            playToneSequence(
                notes = listOf(
                    ToneNote(freqHz = 360.0, durationMs = 55, volume = 0.16f, sweepToHz = 510.0)
                )
            )
        }
    }

    fun playCopyChime() {
        if (isMuted) return
        scope.launch {
            playToneSequence(
                notes = listOf(
                    ToneNote(freqHz = 660.0, durationMs = 65, volume = 0.20f),
                    ToneNote(freqHz = 880.0, durationMs = 95, volume = 0.22f)
                )
            )
        }
    }

    fun playCelebrationChord() {
        if (isMuted) return
        scope.launch {
            // Pleasant ascending major chord arpeggio (C5 - E5 - G5 - C6)
            playToneSequence(
                notes = listOf(
                    ToneNote(freqHz = 523.25, durationMs = 80, volume = 0.22f),
                    ToneNote(freqHz = 659.25, durationMs = 80, volume = 0.22f),
                    ToneNote(freqHz = 783.99, durationMs = 90, volume = 0.24f),
                    ToneNote(freqHz = 1046.50, durationMs = 190, volume = 0.26f)
                )
            )
        }
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Float,
        val sweepToHz: Double? = null
    )

    private fun playToneSequence(notes: List<ToneNote>) {
        runCatching {
            val sampleRate = 22050
            val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
            if (totalSamples <= 0) return

            val pcm = ShortArray(totalSamples)
            var offset = 0

            notes.forEach { note ->
                val count = (sampleRate * note.durationMs) / 1000
                var phase = 0.0
                for (i in 0 until count) {
                    val progress = i.toDouble() / count.coerceAtLeast(1)
                    val currentFreq = if (note.sweepToHz != null) {
                        note.freqHz + (note.sweepToHz - note.freqHz) * progress
                    } else {
                        note.freqHz
                    }
                    // Smooth attack + exponential decay envelope to prevent clicks
                    val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                    val decay = exp(-4.2 * progress)
                    val envelope = attack * decay

                    phase += 2.0 * PI * currentFreq / sampleRate
                    val sampleValue = sin(phase) * envelope * note.volume
                    pcm[offset + i] = (sampleValue * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                offset += count
            }

            val bufferBytes = pcm.size * 2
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((notes.sumOf { it.durationMs } + 40).toLong())
            track.stop()
            track.release()
        }
    }
}
