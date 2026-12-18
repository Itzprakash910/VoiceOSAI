# VOICE OS AI — Android Starter Project

यह Kotlin + Jetpack Compose आधारित शुरुआती Android Studio project है।

## इसमें क्या है
- Voice dashboard UI
- Runtime microphone permission
- Android SpeechRecognizer से one-shot voice input
- Hindi-first recognition hint
- Text-to-speech response foundation
- सीमित deterministic command parser
- Settings और YouTube launch actions
- Command history
- Accessibility settings तक user navigation
- AccessibilityService का opt-in foundation (कोई autonomous action नहीं)

## Build करने के लिए
1. Android Studio का current stable version install करें।
2. इस ZIP को extract करें।
3. Android Studio में `VoiceOSAI` folder खोलें।
4. Gradle sync करें और आवश्यक Android SDK platform install करें।
5. USB debugging चालू करके Android phone connect करें।
6. Run दबाएँ।

## Package
`com.voiceosai.app`

इसे release से पहले अपने organization/domain के अनुसार बदलें।

## Important
- यह starter source project है, prebuilt APK नहीं।
- इस environment में Android SDK/Gradle build चलाकर compile verification नहीं की गई।
- SpeechRecognizer का language availability device/provider पर निर्भर है; इस sample में Hindi-first locale hint है, पूर्ण multilingual auto-detection नहीं।
- Accessibility service intentionally inert है। इसे चालू करने से पहले disability-focused use cases, prominent disclosure, affirmative consent, privacy review और Google Play declaration/policy review पूरा करें।
- Google Play policy autonomous agent द्वारा Accessibility API से actions plan और execute करने पर रोक लगाती है, सिवाय पात्र accessibility tools के अपने core disability-support उद्देश्य के भीतर।
- Payment, OTP, password, banking PIN, message sending और deletion actions इस starter में implement नहीं हैं।
- API keys को कभी source code में hardcode न करें; production में secure backend और rate limits रखें।

## अगला engineering milestone
1. Permission rationale और privacy screens
2. Language selection + recognition fallback
3. Unit-tested intent/action registry
4. Safe confirmation workflow
5. Accessibility feature research with real users and policy review
6. Device matrix testing (Android versions and OEM variants)
