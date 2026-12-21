package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Synthesizes a subtle, tactile graphite pencil-shading scratch sound
 * (circular swirl envelope over softly band-limited noise) without bundled audio assets.
 */
class PencilSoundPlayer {
    private val sampleRate = 22050
    private val scope = CoroutineScope(Dispatchers.Default)

    private val scratchPcm: ShortArray by lazy {
        val durationSec = 0.34
        val totalSamples = (sampleRate * durationSec).toInt()
        val samples = ShortArray(totalSamples)
        var prev = 0.0
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / totalSamples
            // Smooth attack and decay
            val overallEnv = sin(progress * PI)
            // 3.5 quick circular pencil strokes
            val strokeEnv = 0.45 + 0.55 * kotlin.math.abs(sin(progress * PI * 3.5))
            // Soft filtered white noise for paper friction texture
            val white = Random.nextDouble(-1.0, 1.0)
            val filtered = (white * 0.55) + (prev * 0.45)
            prev = filtered
            val highPass = white - filtered * 0.4
            val value = highPass * overallEnv * strokeEnv * 0.22
            samples[i] = (value * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        samples
    }

    fun playScratch() {
        scope.launch {
            runCatching {
                val pcm = scratchPcm
                val bufferSizeBytes = pcm.size * 2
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
                    .setBufferSizeInBytes(bufferSizeBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep(420)
                track.release()
            }
        }
    }
}
