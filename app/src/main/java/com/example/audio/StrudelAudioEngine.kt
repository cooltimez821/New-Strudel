package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val activePatternId: String? = null,
    val activeCode: String = "",
    val activeStep: Int = -1,
    val cycleCount: Int = 0,
    val bpm: Int = 120,
    val errorMessage: String? = null
)

/**
 * Pure Kotlin PCM synthesizer & loop scheduler for Strudel drum patterns.
 * Uses Android AudioTrack so playback works instantly offline with zero external audio assets.
 */
class StrudelAudioEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    @Volatile
    private var liveParsed: ParseResult.Success? = null

    @Volatile
    private var liveBpm: Int = 120

    private val sampleCache = mutableMapOf<String, FloatArray>()

    fun togglePlay(patternId: String, code: String) {
        val current = _state.value
        if (current.isPlaying && current.activePatternId == patternId) {
            stop()
            return
        }
        play(patternId, code)
    }

    fun play(patternId: String, code: String) {
        val result = StrudelParser.parse(code)
        if (result is ParseResult.Error) {
            stop()
            _state.value = _state.value.copy(
                isPlaying = false,
                activePatternId = null,
                errorMessage = result.message
            )
            return
        }

        val parsed = result as ParseResult.Success
        liveParsed = parsed
        _state.value = _state.value.copy(
            isPlaying = true,
            activePatternId = patternId,
            activeCode = code,
            errorMessage = null
        )

        if (playJob?.isActive == true) {
            return
        }

        playJob = scope.launch {
            val bufferSamples = 512
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(bufferSamples * 4)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBufBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            val activeVoices = mutableListOf<Voice>()
            val pcmOut = ShortArray(bufferSamples)
            val delayLine = FloatArray((sampleRate * 0.14).toInt())
            var delayIdx = 0

            var cycleIndex = 0
            var cycleSamplePos = 0L
            var cycleEvents: List<StrudelEvent> = liveParsed?.let {
                StrudelParser.evaluateCycleEvents(it, 0)
            } ?: emptyList()
            var nextEventIdx = 0
            var lastEmittedStep = -1

            try {
                track.play()
                while (isActive && _state.value.isPlaying) {
                    val bpm = liveBpm.coerceIn(60, 200)
                    // 4 beats per cycle
                    val samplesPerCycle = ((sampleRate * 60.0 * 4.0) / bpm).toLong().coerceAtLeast(2205L)

                    val mixBuffer = FloatArray(bufferSamples)

                    for (i in 0 until bufferSamples) {
                        // Start new cycle when reaching end
                        if (cycleSamplePos >= samplesPerCycle) {
                            cycleSamplePos = 0L
                            cycleIndex++
                            nextEventIdx = 0
                            cycleEvents = liveParsed?.let {
                                StrudelParser.evaluateCycleEvents(it, cycleIndex)
                            } ?: emptyList()
                        }

                        val currentFrac = cycleSamplePos.toDouble() / samplesPerCycle.toDouble()

                        // Trigger due events
                        while (nextEventIdx < cycleEvents.size && cycleEvents[nextEventIdx].startFraction <= currentFrac) {
                            val ev = cycleEvents[nextEventIdx]
                            val pcm = getSample(ev.sample, ev.variation)
                            activeVoices += Voice(
                                data = pcm,
                                pos = 0.0,
                                rate = ev.speed.coerceIn(0.25f, 4.0f),
                                gain = (ev.gain * 0.55f).coerceIn(0f, 1.0f),
                                room = ev.room.coerceIn(0f, 1f)
                            )
                            nextEventIdx++
                        }

                        // Sum active voices + reverb send
                        var dry = 0f
                        var reverbSend = 0f
                        var v = activeVoices.size - 1
                        while (v >= 0) {
                            val voice = activeVoices[v]
                            val idx = voice.pos.toInt()
                            if (idx >= voice.data.size) {
                                activeVoices.removeAt(v)
                            } else {
                                val s = voice.data[idx] * voice.gain
                                dry += s
                                if (voice.room > 0f) {
                                    reverbSend += s * voice.room
                                }
                                voice.pos += voice.rate
                            }
                            v--
                        }

                        // Simple warm feedback delay line for .room() reverb
                        val delayed = delayLine[delayIdx]
                        delayLine[delayIdx] = (reverbSend * 0.6f + delayed * 0.48f).coerceIn(-1.5f, 1.5f)
                        delayIdx = (delayIdx + 1) % delayLine.size

                        val sampleOut = softClip(dry + delayed * 0.42f)
                        mixBuffer[i] = sampleOut
                        cycleSamplePos++
                    }

                    // Update UI step indicator on 16-step grid
                    val curStep = ((cycleSamplePos.toDouble() / samplesPerCycle.toDouble()) * 16.0)
                        .toInt()
                        .coerceIn(0, 15)
                    if (curStep != lastEmittedStep) {
                        lastEmittedStep = curStep
                        _state.value = _state.value.copy(
                            activeStep = curStep,
                            cycleCount = cycleIndex
                        )
                    }

                    for (i in 0 until bufferSamples) {
                        pcmOut[i] = (mixBuffer[i] * 32767f).toInt().coerceIn(-32768, 32767).toShort()
                    }
                    track.write(pcmOut, 0, pcmOut.size)
                }
            } finally {
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun updateLiveCodeIfPlaying(patternId: String, code: String) {
        val current = _state.value
        if (!current.isPlaying || current.activePatternId != patternId) return
        when (val result = StrudelParser.parse(code)) {
            is ParseResult.Success -> {
                liveParsed = result
                _state.value = current.copy(activeCode = code, errorMessage = null)
            }
            is ParseResult.Error -> {
                _state.value = current.copy(errorMessage = result.message)
            }
        }
    }

    fun setBpm(newBpm: Int) {
        val clamped = newBpm.coerceIn(60, 200)
        liveBpm = clamped
        _state.value = _state.value.copy(bpm = clamped)
    }

    fun stop() {
        _state.value = _state.value.copy(
            isPlaying = false,
            activePatternId = null,
            activeStep = -1
        )
        playJob?.cancel()
        playJob = null
        liveParsed = null
    }

    fun release() {
        stop()
    }

    private fun getSample(name: String, variation: Int): FloatArray {
        val key = "$name:${variation.coerceIn(0, 5)}"
        return synchronized(sampleCache) {
            sampleCache.getOrPut(key) {
                synthesizeSample(name, variation.coerceIn(0, 5))
            }
        }
    }

    private fun synthesizeSample(name: String, variation: Int): FloatArray {
        val rng = Random(name.hashCode() * 17 + variation)
        return when (name) {
            "bd" -> synthKick(variation)
            "sd" -> synthSnare(variation, rng)
            "hh" -> synthHat(durationSec = 0.055 + variation * 0.012, brightness = 0.85f, rng = rng)
            "oh" -> synthHat(durationSec = 0.28 + variation * 0.04, brightness = 0.72f, rng = rng)
            "cp" -> synthClap(variation, rng)
            "cy" -> synthHat(durationSec = 0.55, brightness = 0.65f, rng = rng)
            "mt" -> synthTom(freqStart = 190.0 + variation * 20.0, freqEnd = 95.0, durationSec = 0.22)
            "lt" -> synthTom(freqStart = 125.0 + variation * 12.0, freqEnd = 58.0, durationSec = 0.28)
            "piano" -> synthPiano(variation)
            else -> synthKick(0)
        }
    }

    private fun synthKick(variation: Int): FloatArray {
        val len = (sampleRate * (0.28 + variation * 0.03)).toInt()
        val data = FloatArray(len)
        val startFreq = 135.0 + variation * 18.0
        val endFreq = 44.0 + variation * 4.0
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val pitchEnv = exp(-t * 28.0)
            val freq = endFreq + (startFreq - endFreq) * pitchEnv
            phase += 2.0 * PI * freq / sampleRate
            val ampEnv = exp(-t * (11.0 - variation * 0.8))
            val click = if (t < 0.008) sin(2.0 * PI * 900.0 * t) * exp(-t * 450.0) * 0.35 else 0.0
            data[i] = ((sin(phase) * ampEnv * 1.15) + click).toFloat().coerceIn(-1f, 1f)
        }
        return data
    }

    private fun synthSnare(variation: Int, rng: Random): FloatArray {
        val len = (sampleRate * 0.19).toInt()
        val data = FloatArray(len)
        var phase = 0.0
        val toneFreq = 175.0 + variation * 24.0
        var prevNoise = 0f
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val toneEnv = exp(-t * 26.0)
            val noiseEnv = exp(-t * (18.0 - variation * 1.2))
            phase += 2.0 * PI * (toneFreq - 45.0 * (1.0 - toneEnv)) / sampleRate
            val white = rng.nextFloat() * 2f - 1f
            // Simple high-pass filter on noise
            val hp = white - prevNoise * 0.7f
            prevNoise = white
            data[i] = (sin(phase) * toneEnv * 0.55 + hp * noiseEnv * 0.7).toFloat().coerceIn(-1f, 1f)
        }
        return data
    }

    private fun synthHat(durationSec: Double, brightness: Float, rng: Random): FloatArray {
        val len = (sampleRate * durationSec).toInt()
        val data = FloatArray(len)
        var prev = 0f
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t / (durationSec * 0.28))
            val white = rng.nextFloat() * 2f - 1f
            val hp = white - prev * brightness
            prev = white
            val metallic = sin(2.0 * PI * 5400.0 * t) * 0.15 + sin(2.0 * PI * 7850.0 * t) * 0.12
            data[i] = ((hp * 0.52 + metallic) * env).toFloat().coerceIn(-1f, 1f)
        }
        return data
    }

    private fun synthClap(variation: Int, rng: Random): FloatArray {
        val len = (sampleRate * 0.22).toInt()
        val data = FloatArray(len)
        val taps = doubleArrayOf(0.0, 0.011, 0.022, 0.032)
        var prev = 0f
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            var env = 0.0
            for (tap in taps) {
                val dt = t - tap
                if (dt >= 0.0) {
                    val decay = if (tap == taps.last()) 15.0 else 95.0
                    env += exp(-dt * decay)
                }
            }
            val white = rng.nextFloat() * 2f - 1f
            val bp = (white - prev * (0.55f - variation * 0.05f)) * 0.65f
            prev = white
            data[i] = (bp * env * 0.55).toFloat().coerceIn(-1f, 1f)
        }
        return data
    }

    private fun synthTom(freqStart: Double, freqEnd: Double, durationSec: Double): FloatArray {
        val len = (sampleRate * durationSec).toInt()
        val data = FloatArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val freq = freqEnd + (freqStart - freqEnd) * exp(-t * 16.0)
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 9.5)
            data[i] = (sin(phase) * env * 0.95).toFloat()
        }
        return data
    }

    private fun synthPiano(variation: Int): FloatArray {
        val notes = doubleArrayOf(261.63, 329.63, 392.00, 523.25, 440.0, 293.66)
        val freq = notes[variation % notes.size]
        val len = (sampleRate * 0.45).toInt()
        val data = FloatArray(len)
        for (i in 0 until len) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 5.2)
            val s = sin(2.0 * PI * freq * t) * 0.65 +
                sin(2.0 * PI * freq * 2.0 * t) * 0.25 +
                sin(2.0 * PI * freq * 3.0 * t) * 0.1
            data[i] = (s * env * 0.7).toFloat()
        }
        return data
    }

    private fun softClip(x: Float): Float = when {
        x > 1.2f -> 0.95f
        x < -1.2f -> -0.95f
        else -> x - (x * x * x) / 6f
    }

    private class Voice(
        val data: FloatArray,
        var pos: Double,
        val rate: Float,
        val gain: Float,
        val room: Float
    )
}
