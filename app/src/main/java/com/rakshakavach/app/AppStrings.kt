package com.rakshakavach.app

import android.content.Context

object AppStrings {
    
    private const val PREFS_NAME = "app_settings"
    private const val KEY_LANGUAGE = "language"
    
    enum class Language(val code: String) {
        ENGLISH("en"),
        HINDI("hi")
    }
    
    fun getLanguage(context: Context): Language {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val code = prefs.getString(KEY_LANGUAGE, "en") ?: "en"
        return if (code == "hi") Language.HINDI else Language.ENGLISH
    }
    
    fun setLanguage(context: Context, language: Language) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.code)
            .apply()
    }
    
    fun isHindi(context: Context): Boolean = getLanguage(context) == Language.HINDI
    
    fun get(context: Context): Strings {
        return if (isHindi(context)) hindiStrings else englishStrings
    }
    
    private val englishStrings = Strings(
        appName = "RakshaKavach",
        appTagline = "AI-Powered Scam Protection",
        
        voiceMonitor = "🎤 Voice Monitor",
        screenshot = "📸 Screenshot",
        settings = "⚙️ Settings",
        
        tapToStart = "TAP TO START",
        protectionActive = "PROTECTION ACTIVE",
        listening = "Listening for scams...",
        listeningQuiet = "Listening... (Quiet)",
        listeningSafe = "Listening... (Safe)",
        analyzingAudio = "Analyzing audio...",
        protectionStopped = "Protection stopped",
        starting = "Starting...",
        speakerphoneMode = "📞 Speakerphone Mode",
        speakerphoneInstructions = "1. Put your call on speaker\n2. Tap the button above to start\n3. AI will monitor for scam patterns\n4. You'll be alerted if a scam is detected",
        
        screenshotScanner = "Screenshot Scanner",
        pickFromGallery = "Pick from Gallery",
        orShareFromApp = "Or share from any app:",
        shareInstructions = "1. Take a screenshot of suspicious message\n2. Open the screenshot in Gallery\n3. Tap Share → RakshaKavach\n4. Get instant AI analysis!",
        analyzingScreenshot = "Analyzing screenshot...",
        detects = "Detects: Phishing links • Fake bank messages\nScam offers • Malware APKs",
        
        scamDetected = "🚨 SCAM DETECTED!",
        looksSafe = "✅ LOOKS SAFE",
        analysisFailed = "⚠️ ANALYSIS FAILED",
        iUnderstand = "I Understand",
        great = "Great!",
        tryAgain = "Try Again",
        confidence = "Confidence",
        
        trustedGuardian = "Trusted Guardian",
        guardianDescription = "Set up family members to receive SOS alerts when high-confidence scams are detected.",
        enableGuardianAlerts = "Enable Guardian Alerts",
        sosAlertsActive = "SOS alerts are active",
        turnOnToEnable = "Turn on to enable",
        yourName = "Your Name",
        yourNamePlaceholder = "e.g., Dad, Mom, Grandpa",
        yourNameHint = "This name will appear in the SOS message",
        guardianName = "Guardian's Name",
        guardianNamePlaceholder = "e.g., Rahul, Priya",
        guardianPhone = "Guardian's Phone Number",
        guardianPhonePlaceholder = "10-digit mobile number",
        grantSmsPermission = "Grant SMS Permission",
        smsPermissionRequired = "⚠️ SMS permission is required to send SOS alerts",
        smsPermissionGranted = "SMS Permission Granted",
        guardianAlertsReady = "✅ Guardian Alerts Ready!",
        guardianAlertsReadyDesc = "When a high-confidence scam (≥90%) is detected, your guardians will receive an SOS SMS.",
        howItWorks = "ℹ️ How it works",
        howItWorksDesc = "1. Enable Guardian Alerts above\n2. Add guardian phone numbers\n3. Grant SMS permission\n4. When AI detects a scam with ≥90% confidence, an SOS is sent automatically",
        addGuardian = "➕ Add Guardian",
        maxGuardiansReached = "Maximum 3 guardians allowed",
        deleteGuardian = "Delete",
        guardian = "Guardian",
        
        language = "Language",
        english = "English",
        hindi = "हिंदी",
        
        sosTitle = "🚨 RakshaKavach SOS Alert!",
        sosBody = "may be targeted by a scam!",
        sosReason = "Reason",
        sosAction = "Please check on them immediately.",
        
        errorLoadingImage = "Failed to load shared image. The file may be inaccessible.",
        sosSent = "SOS sent to",
        sosFailedToSend = "Failed to send SOS"
    )
    
    private val hindiStrings = Strings(
        appName = "रक्षा कवच",
        appTagline = "AI-संचालित धोखाधड़ी सुरक्षा",
        
        voiceMonitor = "🎤 आवाज़ निगरानी",
        screenshot = "📸 स्क्रीनशॉट",
        settings = "⚙️ सेटिंग्स",
        
        tapToStart = "शुरू करने के लिए टैप करें",
        protectionActive = "सुरक्षा चालू है",
        listening = "धोखाधड़ी की निगरानी...",
        listeningQuiet = "सुन रहे हैं... (शांत)",
        listeningSafe = "सुन रहे हैं... (सुरक्षित)",
        analyzingAudio = "ऑडियो विश्लेषण...",
        protectionStopped = "सुरक्षा बंद है",
        starting = "शुरू हो रहा है...",
        speakerphoneMode = "📞 स्पीकर मोड",
        speakerphoneInstructions = "1. कॉल को स्पीकर पर रखें\n2. शुरू करने के लिए ऊपर टैप करें\n3. AI धोखाधड़ी पैटर्न की निगरानी करेगा\n4. धोखाधड़ी मिलने पर अलर्ट मिलेगा",
        
        screenshotScanner = "स्क्रीनशॉट स्कैनर",
        pickFromGallery = "गैलरी से चुनें",
        orShareFromApp = "या किसी ऐप से शेयर करें:",
        shareInstructions = "1. संदिग्ध संदेश का स्क्रीनशॉट लें\n2. गैलरी में स्क्रीनशॉट खोलें\n3. शेयर → रक्षा कवच टैप करें\n4. तुरंत AI विश्लेषण पाएं!",
        analyzingScreenshot = "स्क्रीनशॉट विश्लेषण...",
        detects = "पता लगाता है: फ़िशिंग लिंक • फर्जी बैंक संदेश\nधोखाधड़ी ऑफ़र • मैलवेयर APK",
        
        scamDetected = "🚨 धोखाधड़ी का पता चला!",
        looksSafe = "✅ सुरक्षित लग रहा है",
        analysisFailed = "⚠️ विश्लेषण विफल",
        iUnderstand = "समझ गया",
        great = "बढ़िया!",
        tryAgain = "पुनः प्रयास करें",
        confidence = "विश्वास स्तर",
        
        trustedGuardian = "विश्वसनीय अभिभावक",
        guardianDescription = "उच्च-विश्वास धोखाधड़ी का पता चलने पर SOS अलर्ट प्राप्त करने के लिए परिवार के सदस्यों को सेट करें।",
        enableGuardianAlerts = "अभिभावक अलर्ट सक्षम करें",
        sosAlertsActive = "SOS अलर्ट चालू है",
        turnOnToEnable = "चालू करने के लिए टैप करें",
        yourName = "आपका नाम",
        yourNamePlaceholder = "जैसे: पापा, मम्मी, दादाजी",
        yourNameHint = "यह नाम SOS संदेश में दिखेगा",
        guardianName = "अभिभावक का नाम",
        guardianNamePlaceholder = "जैसे: राहुल, प्रिया",
        guardianPhone = "अभिभावक का फ़ोन नंबर",
        guardianPhonePlaceholder = "10-अंकीय मोबाइल नंबर",
        grantSmsPermission = "SMS अनुमति दें",
        smsPermissionRequired = "⚠️ SOS अलर्ट भेजने के लिए SMS अनुमति आवश्यक है",
        smsPermissionGranted = "SMS अनुमति मिल गई",
        guardianAlertsReady = "✅ अभिभावक अलर्ट तैयार!",
        guardianAlertsReadyDesc = "जब उच्च-विश्वास धोखाधड़ी (≥90%) का पता चलता है, आपके अभिभावकों को SOS SMS मिलेगा।",
        howItWorks = "ℹ️ यह कैसे काम करता है",
        howItWorksDesc = "1. ऊपर अभिभावक अलर्ट सक्षम करें\n2. अभिभावक के फ़ोन नंबर जोड़ें\n3. SMS अनुमति दें\n4. जब AI ≥90% विश्वास के साथ धोखाधड़ी का पता लगाता है, SOS स्वचालित रूप से भेजा जाता है",
        addGuardian = "➕ अभिभावक जोड़ें",
        maxGuardiansReached = "अधिकतम 3 अभिभावक",
        deleteGuardian = "हटाएं",
        guardian = "अभिभावक",
        
        language = "भाषा",
        english = "English",
        hindi = "हिंदी",
        
        sosTitle = "🚨 रक्षा कवच SOS अलर्ट!",
        sosBody = "को धोखाधड़ी का खतरा हो सकता है!",
        sosReason = "कारण",
        sosAction = "कृपया तुरंत उनसे संपर्क करें।",
        
        errorLoadingImage = "छवि लोड करने में विफल। फ़ाइल पहुंच योग्य नहीं हो सकती।",
        sosSent = "SOS भेजा गया",
        sosFailedToSend = "SOS भेजने में विफल"
    )
    
    data class Strings(
        val appName: String,
        val appTagline: String,
        
        val voiceMonitor: String,
        val screenshot: String,
        val settings: String,
        
        val tapToStart: String,
        val protectionActive: String,
        val listening: String,
        val listeningQuiet: String,
        val listeningSafe: String,
        val analyzingAudio: String,
        val protectionStopped: String,
        val starting: String,
        val speakerphoneMode: String,
        val speakerphoneInstructions: String,
        
        val screenshotScanner: String,
        val pickFromGallery: String,
        val orShareFromApp: String,
        val shareInstructions: String,
        val analyzingScreenshot: String,
        val detects: String,
        
        val scamDetected: String,
        val looksSafe: String,
        val analysisFailed: String,
        val iUnderstand: String,
        val great: String,
        val tryAgain: String,
        val confidence: String,
        
        val trustedGuardian: String,
        val guardianDescription: String,
        val enableGuardianAlerts: String,
        val sosAlertsActive: String,
        val turnOnToEnable: String,
        val yourName: String,
        val yourNamePlaceholder: String,
        val yourNameHint: String,
        val guardianName: String,
        val guardianNamePlaceholder: String,
        val guardianPhone: String,
        val guardianPhonePlaceholder: String,
        val grantSmsPermission: String,
        val smsPermissionRequired: String,
        val smsPermissionGranted: String,
        val guardianAlertsReady: String,
        val guardianAlertsReadyDesc: String,
        val howItWorks: String,
        val howItWorksDesc: String,
        val addGuardian: String,
        val maxGuardiansReached: String,
        val deleteGuardian: String,
        val guardian: String,
        
        val language: String,
        val english: String,
        val hindi: String,
        
        val sosTitle: String,
        val sosBody: String,
        val sosReason: String,
        val sosAction: String,
        
        val errorLoadingImage: String,
        val sosSent: String,
        val sosFailedToSend: String
    )
}
