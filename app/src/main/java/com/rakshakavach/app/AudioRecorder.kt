package com.rakshakavach.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlin.coroutines.coroutineContext
import kotlin.math.sqrt

class AudioRecorder(private val context: Context) {
    
    companion object {
        private const val SAMPLE_RATE = 16000
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val CHUNK_DURATION_MS = 10000L
        private const val SILENCE_THRESHOLD = 30
    }
    
    private var audioRecord: AudioRecord? = null
    private val bufferSize: Int by lazy {
        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
        maxOf(minBuffer, SAMPLE_RATE * 2 * 5)
    }
    
    fun hasPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun startRecording(): Flow<AudioChunk> = flow {
        if (!hasPermission()) {
            emit(AudioChunk.Error("Microphone permission not granted"))
            return@flow
        }
        
        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize
            )
            
            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                emit(AudioChunk.Error("Failed to initialize AudioRecord"))
                return@flow
            }
            
            audioRecord?.startRecording()
            emit(AudioChunk.Started)
            
            val buffer = ShortArray(bufferSize / 2)
            
            while (coroutineContext.isActive) {
                val startTime = System.currentTimeMillis()
                val audioData = mutableListOf<Short>()
                
                while (System.currentTimeMillis() - startTime < CHUNK_DURATION_MS && coroutineContext.isActive) {
                    val readResult = audioRecord?.read(buffer, 0, buffer.size) ?: -1
                    
                    if (readResult > 0) {
                        audioData.addAll(buffer.take(readResult))
                    } else if (readResult < 0) {
                        emit(AudioChunk.Error("AudioRecord read error: $readResult"))
                        break
                    }
                    
                    delay(100)
                }
                
                if (audioData.isNotEmpty()) {
                    val byteArray = shortArrayToByteArray(audioData.toShortArray())
                    val rms = calculateRMS(audioData.toShortArray())
                    
                    emit(AudioChunk.Data(byteArray, rms))
                }
            }
        } catch (e: SecurityException) {
            emit(AudioChunk.Error("Permission denied: ${e.message}"))
        } catch (e: Exception) {
            emit(AudioChunk.Error("Recording error: ${e.message}"))
        } finally {
            stopRecording()
        }
    }.flowOn(Dispatchers.IO)
    
    fun stopRecording() {
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
        } finally {
            audioRecord = null
        }
    }
    
    private fun shortArrayToByteArray(shorts: ShortArray): ByteArray {
        val bytes = ByteArray(shorts.size * 2)
        for (i in shorts.indices) {
            bytes[i * 2] = (shorts[i].toInt() and 0xFF).toByte()
            bytes[i * 2 + 1] = (shorts[i].toInt() shr 8 and 0xFF).toByte()
        }
        return bytes
    }
    
    private fun calculateRMS(samples: ShortArray): Int {
        if (samples.isEmpty()) return 0
        var sum = 0.0
        for (sample in samples) {
            sum += sample * sample
        }
        return sqrt(sum / samples.size).toInt()
    }
}

sealed class AudioChunk {
    object Started : AudioChunk()
    object Silence : AudioChunk()
    data class Data(val bytes: ByteArray, val rms: Int) : AudioChunk() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false
            other as Data
            return bytes.contentEquals(other.bytes) && rms == other.rms
        }
        override fun hashCode(): Int = 31 * bytes.contentHashCode() + rms
    }
    data class Error(val message: String) : AudioChunk()
}
