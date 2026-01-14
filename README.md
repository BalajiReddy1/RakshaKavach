# RakshaKavach 🛡️

**AI-Powered Scam Protection for India**

RakshaKavach (रक्षा कवच) is a native Android application designed to protect vulnerable users, especially seniors, from increasingly sophisticated phone scams and phishing attacks targeting Indians. Using Google's Gemini AI, the app provides real-time scam detection through voice monitoring and screenshot analysis.

## 🌟 Features

### 🎤 Voice Monitor (Speakerphone Mode)
Real-time audio monitoring during phone calls to detect scam patterns:
- **10-second audio chunks analysis** - Continuous monitoring without draining resources
- **Intelligent scam detection** - Identifies common scam tactics:
  - OTP/PIN requests
  - Fake government/bank authority impersonation
  - Urgent payment demands
  - Prize/refund scams
  - "Aadhar will be blocked" threats
- **Instant alerts** - Vibration and visual red alert when scam detected (≥90% confidence)
- **Automatic SOS** - Sends SMS alerts to trusted guardians when high-confidence scams detected

**How to use:**
1. Put your call on speakerphone
2. Tap "Start Protection" in the app
3. Continue your conversation normally
4. Get instant alerts if scam patterns detected

### 📸 Image Scanner
Analyze suspicious messages, emails, and social media content for scams:
- **Multi-source support** - Share screenshots directly from Gallery, WhatsApp, or any app
- **Comprehensive detection** - Identifies:
  - Phishing links and fake URLs
  - Fraudulent bank/UPI messages
  - Fake lottery/prize offers
  - Malware APK links
  - Suspicious sender information
- **Instant results** - Get AI analysis in seconds with confidence scores

**How to use:**
1. Take a screenshot of suspicious message
2. Open screenshot in Gallery
3. Tap Share → RakshaKavach
4. Receive instant AI-powered analysis

### 👨‍👩‍👧 Trusted Guardian Alerts
Family safety network with automatic SOS messaging:
- **Multiple guardians** - Add up to 3 trusted family members
- **Automatic SMS alerts** - When AI detects high-confidence scam (≥90%), guardians receive SOS
- **Bilingual support** - SOS messages in English or Hindi based on user's language preference
- **Detailed context** - SMS includes scam reason and call to action
- **Easy management** - Simple UI to add, edit, or remove guardians

### 🌐 Full Hindi Localization
Complete bilingual support for maximum accessibility:
- **UI localization** - All tabs, buttons, status messages, and dialogs in Hindi
- **SOS messages** - Alerts sent in user's preferred language
- **Easy switching** - Toggle between English and Hindi in Settings

## 🛠️ Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material3
- **AI Engine**: Google Gemini 2.0 Flash
- **Audio Processing**: Android AudioRecord API (16kHz PCM 16-bit)
- **Architecture**: Single-activity with Compose navigation
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)
- **Build System**: Gradle Kotlin DSL with Version Catalogs

## 📋 Prerequisites

- **Android Studio**: Hedgehog (2023.1.1) or newer
- **JDK**: 17 or higher
- **Android Device/Emulator**: Android 8.0 (API 26) or higher
- **Google Gemini API Key**: [Get it here](https://aistudio.google.com/app/apikey)

## 🚀 Setup & Installation

### 1. Clone or Download the Project
```bash
cd "c:\Users\balaj\Downloads\GDG Techsprint hackathon"
```

### 2. Get Your Gemini API Key
1. Visit [Google AI Studio](https://aistudio.google.com/app/apikey)
2. Sign in with your Google account
3. Click "Create API Key"
4. Copy the generated API key

### 3. Configure the API Key
Open `app/src/main/java/com/rakshakavach/app/RakshaAI.kt` and replace the placeholder:

```kotlin
private const val GEMINI_API_KEY = "YOUR_API_KEY_HERE"  // Replace with your actual key
```

### 4. Build the Project

**Option A: Using Android Studio**
1. Open Android Studio
2. Select "Open an Existing Project"
3. Navigate to the project directory
4. Wait for Gradle sync to complete
5. Click ▶️ Run button or press `Shift + F10`

**Option B: Using Command Line**
```bash
# Windows
.\gradlew.bat assembleDebug

# macOS/Linux
./gradlew assembleDebug
```

The APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

### 5. Install on Device
```bash
# Install via ADB
adb install app/build/outputs/apk/debug/app-debug.apk

# Or drag and drop APK to emulator
```

## 📱 Permissions Required

The app requests the following permissions:

| Permission | Purpose | When Requested |
|------------|---------|----------------|
| `RECORD_AUDIO` | Record audio during voice monitoring | First time opening Voice Monitor tab |
| `INTERNET` | Make API calls to Gemini AI | Automatically granted |
| `VIBRATE` | Vibration alerts for scam detection | Automatically granted |
| `SEND_SMS` | Send SOS alerts to guardians | When enabling Guardian Alerts |
| `CAMERA` (optional) | Future feature - currently unused | Not requested |

## 📂 Project Structure

```
app/src/main/java/com/rakshakavach/app/
├── MainActivity.kt          # Main UI with tabbed interface (Voice, Screenshot, Settings)
├── RakshaAI.kt             # Gemini AI integration for audio & image analysis
├── AudioRecorder.kt        # Real-time audio recording with 10-second chunking
├── AudioUtils.kt           # Audio encoding utilities (PCM to FLAC)
├── GuardianManager.kt      # Guardian management and SOS SMS functionality
├── ScamAlertUtils.kt       # Vibration patterns and visual alerts
├── AppStrings.kt           # Bilingual string resources (English/Hindi)
└── ui/theme/
    ├── Color.kt            # Material3 color scheme (SafeGreen, DangerRed, etc.)
    └── Theme.kt            # App theme configuration
```

### Key Components

#### **RakshaAI.kt**
- Handles all Gemini API interactions
- `analyzeAudio(audioBytes, useHindi)` - Analyzes audio for scam patterns
- `analyzeImage(bitmap, useHindi)` - Scans screenshots for phishing/scams
- Returns structured `ScamResult` with confidence scores

#### **AudioRecorder.kt**
- Records audio in 10-second chunks using `AudioRecord`
- Emits `Flow<AudioChunk>` for reactive processing
- Calculates RMS for silence detection
- Configurable sample rate (16kHz) and format (PCM 16-bit)

#### **GuardianManager.kt**
- Manages up to 3 trusted guardians
- Validates phone numbers (10-digit Indian format)
- Sends multi-part SMS alerts with scam context
- Persists settings using SharedPreferences

#### **AppStrings.kt**
- Complete bilingual support (English/Hindi)
- Context-aware string selection based on user preference
- Includes UI strings, SOS messages, and alerts

## 🎯 How It Works

### Voice Monitoring Flow
```
User starts monitoring
    ↓
AudioRecorder captures 10s chunks
    ↓
Audio converted to FLAC format
    ↓
Sent to Gemini 2.0 Flash with scam detection prompt
    ↓
AI analyzes for Indian scam patterns
    ↓
If confidence ≥ 90% → Trigger alert + Send SOS to guardians
    ↓
Display result to user with detailed explanation
```

### Screenshot Analysis Flow
```
User shares screenshot to app
    ↓
Image loaded and scaled for AI processing
    ↓
Sent to Gemini with phishing detection prompt
    ↓
AI scans for fake links, logos, suspicious content
    ↓
Display result with confidence score
    ↓
If scam detected → Show red alert dialog
```

## 🔧 Configuration

### Adjusting Audio Chunk Duration
In `AudioRecorder.kt`:
```kotlin
private const val CHUNK_DURATION_MS = 10000L  // Default: 10 seconds
```

### Changing Scam Confidence Threshold
In `MainActivity.kt`, locate the SOS trigger logic:
```kotlin
if (result.confidence >= 0.90f) {  // 90% threshold
    GuardianManager.sendSOSMessage(context, result.reason)
}
```

### Modifying AI Model
In `RakshaAI.kt`:
```kotlin
private val audioModel = GenerativeModel(
    modelName = "gemini-2.0-flash",  // Change to gemini-1.5-pro for higher accuracy
    apiKey = GEMINI_API_KEY
)
```

## 🧪 Testing

### Testing Voice Monitor
1. Play a scam audio recording on another device
2. Put your phone near the speaker
3. Open RakshaKavach Voice Monitor
4. Tap "Start Protection"
5. Observe real-time analysis and alerts

**Example scam phrases to test:**
- "Your Aadhar card will be blocked"
- "This is State Bank of India, we need your OTP"
- "You have won 25 lakh rupees"
- "KYC update required immediately"

### Testing Screenshot Scanner
1. Create/download fake scam message screenshots
2. Share to RakshaKavach from Gallery
3. Verify detection accuracy and confidence scores

**Test scenarios:**
- Fake bank SMS with suspicious links
- Lottery winning messages
- APK download links from unknown sources
- Impersonated government notifications

### Testing Guardian Alerts
1. Go to Settings tab
2. Enable "Guardian Alerts"
3. Add your own number as guardian (for testing)
4. Enter your name
5. Grant SMS permission
6. Trigger a high-confidence scam detection
7. Verify SOS SMS is received

## 🚨 Known Limitations

- **Requires internet** - AI analysis needs active internet connection
- **Speakerphone requirement** - Voice monitoring works only with speakerphone enabled
- **English/Hindi focus** - Best accuracy for calls in these languages
- **API costs** - Gemini API has free tier limits (check Google AI Studio for quotas)
- **No call recording** - Does not record complete calls, only analyzes 10-second chunks
- **Manual activation** - User must manually start protection before each call

## 🔐 Privacy & Security

- **No data storage** - Audio chunks and screenshots are NOT stored on device
- **No call recording** - Only analyzes live audio in 10-second intervals
- **No cloud storage** - Images and audio sent only to Gemini API for analysis
- **Local guardian data** - Guardian information stored locally using SharedPreferences
- **Permission-based** - All sensitive operations require explicit user consent

## 🤝 Contributing

This project was built for rapid deployment. Areas for improvement:

- [ ] Add support for more Indian languages (Tamil, Telugu, Bengali)
- [ ] Implement background service for automatic call monitoring
- [ ] Add scam pattern database for offline detection
- [ ] Integrate with Truecaller API for caller ID verification
- [ ] Add voice recording playback for proof collection
- [ ] Implement machine learning model for better accuracy
- [ ] Add cloud sync for guardian settings across devices

## 📄 License

MIT License

Copyright (c) 2026 RakshaKavach Team

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

## 🙏 Acknowledgments

- **Google Gemini AI** - Powering the scam detection intelligence
- **Material Design 3** - Beautiful and accessible UI components
- **Jetpack Compose** - Modern Android UI toolkit
- **The elderly in India** - Who inspired this project to combat rising digital fraud

## 📞 Support

For issues, questions, or suggestions:
- Create an issue in this repository
- Check existing issues for solutions
- Review the code documentation for implementation details

---

**Built with ❤️ to protect our loved ones from digital scams**
