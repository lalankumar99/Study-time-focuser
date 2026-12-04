package com.studyfocuspro.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.studyfocuspro.domain.model.AlarmSoundOption
import com.studyfocuspro.domain.model.AmbientMusicOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class SoundSynthesizer(private val context: Context) {

    private var ambientJob: Job? = null
    private var ambientTrack: AudioTrack? = null
    private val audioScope = CoroutineScope(Dispatchers.Default)

    fun triggerAlarmFeedback(soundId: String, vibrate: Boolean) {
        if (vibrate) {
            vibrateDevice(longArrayOf(0, 350, 180, 450, 180, 500))
        }
        val option = AlarmSoundOption.fromId(soundId)
        if (option == AlarmSoundOption.SYSTEM_DEFAULT) {
            playSystemAlarmTone()
        } else {
            playHarmonicChime(option.freqHz, durationMs = 1600)
        }
    }

    fun playSessionCompleteChime(vibrate: Boolean = true) {
        if (vibrate) {
            vibrateDevice(longArrayOf(0, 200, 100, 300))
        }
        playHarmonicChime(freqHz = 784.0, durationMs = 1100)
    }

    fun previewAlarmSound(soundId: String) {
        val option = AlarmSoundOption.fromId(soundId)
        playHarmonicChime(option.freqHz, durationMs = 900)
    }

    private fun playSystemAlarmTone() {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(context, uri)
            ringtone?.play()
        }.onFailure {
            playHarmonicChime(440.0, 1000)
        }
    }

    private fun playHarmonicChime(freqHz: Double, durationMs: Int) {
        audioScope.launch {
            runCatching {
                val sampleRate = 22050
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val samples = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val envelope = (1.0 - (i.toDouble() / numSamples)).coerceIn(0.0, 1.0)
                    val pulse = if ((i / (sampleRate / 4)) % 2 == 0) 1.0 else 0.45
                    val wave = 0.6 * sin(2.0 * PI * freqHz * t) +
                        0.3 * sin(2.0 * PI * (freqHz * 1.5) * t) +
                        0.1 * sin(2.0 * PI * (freqHz * 2.0) * t)
                    samples[i] = (wave * envelope * pulse * Short.MAX_VALUE * 0.55).toInt().toShort()
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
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
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                kotlinx.coroutines.delay(durationMs.toLong() + 150L)
                track.stop()
                track.release()
            }
        }
    }

    fun startAmbientMusic(option: AmbientMusicOption) {
        stopAmbientMusic()
        if (option == AmbientMusicOption.SILENT) return

        ambientJob = audioScope.launch {
            runCatching {
                val sampleRate = 22050
                val chunkSamples = sampleRate / 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(chunkSamples * 2)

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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                ambientTrack = track
                track.play()

                var phase = 0L
                var brownLast = 0.0
                val buffer = ShortArray(chunkSamples)

                while (isActive) {
                    for (i in 0 until chunkSamples) {
                        val t = (phase + i).toDouble() / sampleRate
                        val sampleVal = when (option) {
                            AmbientMusicOption.ALPHA_WAVES -> {
                                // Smooth 220Hz + 230Hz 10Hz alpha beat
                                0.5 * sin(2.0 * PI * 220.0 * t) + 0.5 * sin(2.0 * PI * 230.0 * t)
                            }
                            AmbientMusicOption.WARM_LOFI_PAD -> {
                                // Warm F-major7 ambient synth pad
                                val lfo = 0.7 + 0.3 * sin(2.0 * PI * 0.25 * t)
                                lfo * (
                                    0.40 * sin(2.0 * PI * 174.61 * t) +
                                        0.30 * sin(2.0 * PI * 220.00 * t) +
                                        0.20 * sin(2.0 * PI * 261.63 * t) +
                                        0.10 * sin(2.0 * PI * 329.63 * t)
                                    )
                            }
                            AmbientMusicOption.PINK_RAIN -> {
                                // Filtered brown/pink rain sound
                                val white = Random.nextDouble(-1.0, 1.0)
                                brownLast = (brownLast + (0.04 * white)) / 1.04
                                (brownLast * 2.5).coerceIn(-0.9, 0.9)
                            }
                            AmbientMusicOption.SILENT -> 0.0
                        }
                        buffer[i] = (sampleVal * Short.MAX_VALUE * 0.18).toInt().toShort()
                    }
                    phase += chunkSamples
                    track.write(buffer, 0, buffer.size)
                }
            }
        }
    }

    fun stopAmbientMusic() {
        ambientJob?.cancel()
        ambientJob = null
        runCatching {
            ambientTrack?.stop()
            ambientTrack?.release()
        }
        ambientTrack = null
    }

    fun vibrateDevice(pattern: LongArray = longArrayOf(0, 250, 120, 250)) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            }
        }
    }
}
