package com.rakshakavach.app

import android.graphics.Bitmap
import android.util.Base64
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object RakshaAI {
    
    private const val GEMINI_API_KEY = "YOUR_GEMINI_API_KEY"

    private val config = generationConfig {
        responseMimeType = "application/json"
    }

    private val textModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.0-flash",
            apiKey = GEMINI_API_KEY.trim(),
            generationConfig = config
        )
    }
    
    private val visionModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.0-flash",
            apiKey = GEMINI_API_KEY.trim(),
            generationConfig = config
        )
    }
    
    private val audioModel by lazy {
        GenerativeModel(
            modelName = "gemini-2.0-flash",
            apiKey = GEMINI_API_KEY.trim(),
            generationConfig = config
        )
    }    
  
    suspend fun analyzeAudio(audioBytes: ByteArray, useHindi: Boolean = false): ScamResult = withContext(Dispatchers.IO) {
        try {
            val wavBytes = AudioUtils.addWavHeader(
                pcmData = audioBytes,
                sampleRate = 16000,
                channels = 1,g
                bitsPerSample = 16
            )
            
            val languageInstruction = if (useHindi) {
                "\n\nIMPORTANT: Respond with the 'reason' field in Hindi language (Devanagari script)."
            } else ""
            
            val prompt = """
                You are a scam call detector for India. Listen to this audio carefully.
                
                ONLY flag as scam if you hear ANY of these specific patterns:
                - Requests for OTP, PIN, CVV, or passwords
                - Claims of "Bank account blocked" or "KYC expired"
                - Impersonation of Police, CBI, Income Tax, RBI officials
                - Threats of arrest, legal action, or account freeze
                - Requests to install AnyDesk, TeamViewer, or any APK
                - Lottery wins, refunds, or government scheme money
                - RTO/traffic challan payment demands
                
                IMPORTANT: Normal conversations like greetings, casual talk, 
                asking "how are you", discussing weather, etc. are NOT scams.
                Only flag REAL scam patterns.
                
                Return ONLY valid JSON:
                {
                    "isScam": true or false,
                    "confidence": 0.0 to 1.0,
                    "reason": "Brief explanation"
                }$languageInstruction
            """.trimIndent()
            
            val response = audioModel.generateContent(
                content {
                    blob("audio/wav", wavBytes)
                    text(prompt)
                }
            )
            
            val responseText = response.text ?: ""
            parseScamResponse(responseText)
        } catch (e: Exception) {
            val errorMsg = e.message ?: "Unknown error"
            when {
                errorMsg.contains("401") || errorMsg.contains("API key") -> 
                    ScamResult.error("Invalid API Key. Check your Gemini key.")
                errorMsg.contains("429") -> 
                    ScamResult.error("Rate limit exceeded. Try again later.")
                errorMsg.contains("400") || errorMsg.contains("code") -> 
                    ScamResult.error("API request error: ${errorMsg.take(100)}")
                else -> 
                    ScamResult.error("Audio analysis failed: ${errorMsg.take(50)}")
            }
        }
    }
    
    suspend fun analyzeImage(bitmap: Bitmap, useHindi: Boolean = false): ScamResult = withContext(Dispatchers.IO) {
        try {
            val languageInstruction = if (useHindi) {
                "\n\nIMPORTANT: Respond with the 'reason' field in Hindi language (Devanagari script)."
            } else ""
            
            val prompt = """
                You are a scam message detector for India. Analyze this screenshot carefully.
                
                SCAM INDICATORS to look for:
                - Fake bank logos or poorly designed graphics
                - Messages asking for OTP, password, or card details
                - Links with suspicious domains (not official bank URLs)
                - Grammar mistakes in official-looking messages
                - Urgent language: "Account blocked", "Act now", "Last warning"
                - Lottery/prize winning messages asking for fees
                - Fake government scheme messages
                - WhatsApp messages from unknown numbers claiming to be banks
                - QR codes with requests to scan for "refunds"
                - APK download links or RTO/traffic challan messages
                
                Analyze the image and return ONLY valid JSON:
                {
                    "isScam": true or false,
                    "confidence": 0.0 to 1.0,
                    "reason": "Detailed explanation in simple language",
                    "category": "phishing" | "impersonation" | "lottery_scam" | "malware" | "safe" | "unknown"
                }$languageInstruction
            """.trimIndent()
            
            val response = visionModel.generateContent(
                content {
                    image(bitmap)
                    text(prompt)
                }
            )
            
            val responseText = response.text ?: ""
            
            val lowerResponse = responseText.lowercase()
            if (lowerResponse.contains("rto") || 
                lowerResponse.contains("apk") || 
                (lowerResponse.contains("download") && lowerResponse.contains("link"))) {
                return@withContext ScamResult(
                    isScam = true,
                    confidence = 0.95f,
                    reason = if (useHindi) "⚠️ मैलवेयर APK / फ़िशिंग लिंक का पता चला!" 
                             else "⚠️ Malware APK / Phishing Link Detected!",
                    category = "malware"
                )
            }
            
            parseScamResponse(responseText)
        } catch (e: Exception) {
            val errorMsg = e.message ?: "Unknown error"
            when {
                errorMsg.contains("401") || errorMsg.contains("API key") -> 
                    ScamResult.error("Invalid API Key. Check your Gemini key.")
                errorMsg.contains("429") -> 
                    ScamResult.error("Rate limit exceeded. Try again later.")
                errorMsg.contains("400") || errorMsg.contains("code") -> 
                    ScamResult.error("API error: ${errorMsg.take(100)}")
                else -> 
                    ScamResult.error("Image analysis failed: ${errorMsg.take(50)}")
            }
        }
    }
    
    private fun parseScamResponse(responseText: String): ScamResult {
        return try {
            val jsonString = responseText
                .replace("```json", "")
                .replace("```", "")
                .trim()
            
            val json = JSONObject(jsonString)
            ScamResult(
                isScam = json.optBoolean("isScam", false),
                confidence = json.optDouble("confidence", 0.0).toFloat(),
                reason = json.optString("reason", "No reason provided"),
                category = json.optString("category", "unknown")
            )
        } catch (e: Exception) {
            val isLikelyScam = responseText.contains("\"isScam\": true", ignoreCase = true) ||
                    responseText.contains("\"isScam\":true", ignoreCase = true) ||
                    responseText.lowercase().contains("scam") ||
                    responseText.lowercase().contains("phishing")
            ScamResult(
                isScam = isLikelyScam,
                confidence = if (isLikelyScam) 0.75f else 0.3f,
                reason = if (isLikelyScam) "Potential scam detected" else "Analysis complete - appears safe"
            )
        }
    }
}

data class ScamResult(
    val isScam: Boolean,
    val confidence: Float,
    val reason: String,
    val category: String = "unknown",
    val isError: Boolean = false
) {
    companion object {
        fun error(message: String) = ScamResult(
            isScam = false,
            confidence = 0f,
            reason = message,
            category = "error",
            isError = true
        )
        
        fun safe(reason: String, confidence: Float = 0.9f) = ScamResult(
            isScam = false,
            confidence = confidence,
            reason = reason,
            category = "safe"
        )
    }
}
