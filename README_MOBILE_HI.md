# VOICE OS AI — Code on the Go (mobile) project

यह project Android फोन पर Code on the Go (CoGo) में खोलने के लिए तैयार किया गया है।

## फोन पर build करने का तरीका
1. ZIP को फोन में डाउनलोड करके Extract करें।
2. केवल official site https://appdevforall.org/code-on-the-go/ से Code on the Go का current 64-bit ARM या 32-bit ARM build चुनें। अधिकांश नए फोन 64-bit ARM होते हैं; अपने फोन की architecture के अनुसार चुनें।
3. App setup में मांगे गए tools, storage और install permissions दें। Wi-Fi पर पहली setup करें। लगभग 3.5GB खाली storage और कम-से-कम 1.5–2GB free RAM; 4GB free RAM बेहतर है।
4. Code on the Go खोलें → Open from folder → इस ZIP को extract किए गए `VoiceOSAI-CoGo` folder तक जाएँ → Use this folder।
5. Project खुलने पर Gradle sync पूरा होने दें। पहली बार dependencies download होने में internet लगेगा।
6. Build/Run या Quick Build चलाएँ। फिर Run/Install की अनुमति दें।
7. APK अलग से चाहिए तो build के बाद command slider का Export विकल्प चुनें और APK export करें।

## Compatibility choices
- Android Gradle Plugin: 8.13.2 (CoGo की documented supported range के भीतर)
- Kotlin + Compose compiler plugin: 2.3.21 (CoGo की shipped Kotlin version)
- Compile/Target SDK: 36
- Minimum SDK: 26
- Compose BOM: 2026.12.00

CoGo की current compatibility limits और setup instructions: https://appdevforall.org/code-on-the-go/

## Starter limitations
- यह source project है, prebuilt APK नहीं।
- इस ZIP की Android compilation यहां execute करके verify नहीं हुई है। अगर CoGo कोई Gradle/sync error दिखाए, उसका screenshot या पूरा error text भेजें।
- अभी commands सीमित हैं: Settings और YouTube launch।
- Speech recognition इस starter में Hindi-first locale hint उपयोग करती है; सभी भाषाओं का auto-detection अभी शामिल नहीं है।
- Accessibility service जानबूझकर inert है। उसे enable या feature-complete करने से पहले prominent disclosure, explicit user consent, वास्तविक accessibility use case और Play policy review आवश्यक है।
- यह starter message sending, calls, payments, OTP, password या banking actions implement नहीं करता।
