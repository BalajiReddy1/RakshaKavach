# RakshaKavach - AI-Powered Scam Protection

A Native Android app to detect scams in India using Google Gemini 1.5 Flash.

## Features

### 🎤 Voice Monitor (Speakerphone Mode)
- Put your call on speaker and tap "Start Protection"
- App records audio in 5-second chunks
- AI analyzes for scam patterns (OTP requests, fake authorities, urgent threats)
- Vibrates and shows Red Alert if scam detected

### 📸 WhatsApp Screenshot Scanner
- Take a screenshot of suspicious messages
- Share it to RakshaKavach from your Gallery
- Get instant AI analysis for phishing, fake logos, scam offers

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material3
- **AI**: Google Gemini 1.5 Flash
- **Build**: Gradle Kotlin DSL + Version Catalogs

## Setup

### 1. Get Gemini API Key
1. Go to [Google AI Studio](https://aistudio.google.com/app/apikey)
2. Create a new API key
3. Open `app/src/main/java/com/rakshakavach/app/RakshaAI.kt`
4. Replace `PLACEHOLDER_API_KEY` with your actual key

### 2. Build & Run
```bash
# Windows
.\gradlew.bat assembleDebug

# macOS/Linux
./gradlew assembleDebug
```

Or open in Android Studio and run directly.

## Project Structure

```
app/src/main/java/com/rakshakavach/app/
├── MainActivity.kt       # Main UI with tabs
├── RakshaAI.kt          # Gemini API integration
├── AudioRecorder.kt     # Microphone recording
├── ScamAlertUtils.kt    # Vibration & alerts
└── ui/theme/            # Material3 theming
```

## Permissions Required

- `RECORD_AUDIO` - For voice monitoring
- `INTERNET` - For Gemini API calls
- `VIBRATE` - For scam alerts

## Hackathon Notes

- Code is intentionally simple and stable (48-hour deadline)
- No complex DI frameworks - just direct instantiation
- Error handling focuses on graceful degradation

## License

MIT License - Built for GDG Techsprint Hackathon
