package com.rakshakavach.app

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

object AudioUtils {
    
    fun addWavHeader(
        pcmData: ByteArray,
        sampleRate: Int = 16000,
        channels: Int = 1,
        bitsPerSample: Int = 16
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8
        val dataSize = pcmData.size
        val fileSize = 36 + dataSize
        
        val buffer = ByteBuffer.allocate(44 + dataSize).apply {
            order(ByteOrder.LITTLE_ENDIAN)
            
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(fileSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1)
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
            put(pcmData)
        }
        
        return buffer.array()
    }
    
    fun calculateDuration(
        pcmData: ByteArray,
        sampleRate: Int = 16000,
        channels: Int = 1,
        bitsPerSample: Int = 16
    ): Float {
        val bytesPerSample = bitsPerSample / 8
        val totalSamples = pcmData.size / (channels * bytesPerSample)
        return totalSamples.toFloat() / sampleRate
    }
}
