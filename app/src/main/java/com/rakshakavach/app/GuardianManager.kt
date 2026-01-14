package com.rakshakavach.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SmsManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

object GuardianManager {
    
    private const val PREFS_NAME = "guardian_prefs"
    private const val KEY_GUARDIANS = "guardians_list"
    private const val KEY_IS_ENABLED = "is_enabled"
    private const val KEY_USER_NAME = "user_name"
    
    const val MAX_GUARDIANS = 3
    
    data class Guardian(
        val name: String = "",
        val phone: String = ""
    ) {
        fun isValid(): Boolean = phone.length >= 10
        
        fun toJson(): JSONObject = JSONObject().apply {
            put("name", name)
            put("phone", phone)
        }
        
        companion object {
            fun fromJson(json: JSONObject): Guardian = Guardian(
                name = json.optString("name", ""),
                phone = json.optString("phone", "")
            )
        }
    }
    
    data class GuardianSettings(
        val guardians: List<Guardian> = emptyList(),
        val userName: String = "",
        val isEnabled: Boolean = false
    ) {
        fun isValid(): Boolean = guardians.any { it.isValid() } && isEnabled
        
        fun getValidGuardians(): List<Guardian> = guardians.filter { it.isValid() }
    }
    
    fun saveSettings(context: Context, settings: GuardianSettings) {
        val guardiansJson = JSONArray().apply {
            settings.guardians.forEach { put(it.toJson()) }
        }
        
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_GUARDIANS, guardiansJson.toString())
            .putString(KEY_USER_NAME, settings.userName)
            .putBoolean(KEY_IS_ENABLED, settings.isEnabled)
            .apply()
    }
    
    fun loadSettings(context: Context): GuardianSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        
        val guardians = mutableListOf<Guardian>()
        try {
            val jsonString = prefs.getString(KEY_GUARDIANS, "[]") ?: "[]"
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                guardians.add(Guardian.fromJson(jsonArray.getJSONObject(i)))
            }
        } catch (e: Exception) {
            val oldName = prefs.getString("guardian_name", null)
            val oldPhone = prefs.getString("guardian_phone", null)
            if (!oldPhone.isNullOrBlank()) {
                guardians.add(Guardian(name = oldName ?: "", phone = oldPhone))
            }
        }
        
        if (guardians.isEmpty()) {
            guardians.add(Guardian())
        }
        
        return GuardianSettings(
            guardians = guardians,
            userName = prefs.getString(KEY_USER_NAME, "") ?: "",
            isEnabled = prefs.getBoolean(KEY_IS_ENABLED, false)
        )
    }
    
    fun hasSmsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    fun sendSOSMessage(context: Context, scamReason: String): Int {
        val settings = loadSettings(context)
        
        if (!settings.isValid()) {
            return 0
        }
        
        if (!hasSmsPermission(context)) {
            return 0
        }
        
        val strings = AppStrings.get(context)
        var sentCount = 0
        
        val validGuardians = settings.getValidGuardians()
        
        for (guardian in validGuardians) {
            try {
                val smsManager = SmsManager.getDefault()
                val userName = settings.userName.ifBlank { "Your family member" }
                
                val message = """
                    ${strings.sosTitle}
                    
                    $userName ${strings.sosBody}
                    
                    ${strings.sosReason}: $scamReason
                    
                    ${strings.sosAction}
                """.trimIndent()
                
                val parts = smsManager.divideMessage(message)
                smsManager.sendMultipartTextMessage(
                    guardian.phone,
                    null,
                    parts,
                    null,
                    null
                )
                
                sentCount++
            } catch (e: Exception) {
            }
        }
        
        if (sentCount > 0) {
            val guardianNames = validGuardians.take(sentCount).map { it.name.ifBlank { it.phone } }.joinToString(", ")
            Toast.makeText(context, "${strings.sosSent} $guardianNames", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, strings.sosFailedToSend, Toast.LENGTH_SHORT).show()
        }
        
        return sentCount
    }
}
