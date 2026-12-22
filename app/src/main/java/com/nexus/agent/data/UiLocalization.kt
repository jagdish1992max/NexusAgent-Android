package com.nexus.agent.data

/** UI language options. "auto" follows the selected voice language when supported. */
data class UiLanguageOption(val label: String, val tag: String)

val UI_LANGUAGE_OPTIONS = listOf(
    UiLanguageOption("Follow voice language (Auto)", "auto"),
    UiLanguageOption("English", "en"),
    UiLanguageOption("हिन्दी (Hindi)", "hi"),
    UiLanguageOption("বাংলা (Bengali)", "bn"),
    UiLanguageOption("ગુજરાતી (Gujarati)", "gu"),
    UiLanguageOption("ಕನ್ನಡ (Kannada)", "kn"),
    UiLanguageOption("മലയാളം (Malayalam)", "ml"),
    UiLanguageOption("मराठी (Marathi)", "mr"),
    UiLanguageOption("ਪੰਜਾਬੀ (Punjabi)", "pa"),
    UiLanguageOption("தமிழ் (Tamil)", "ta"),
    UiLanguageOption("తెలుగు (Telugu)", "te"),
    UiLanguageOption("اردو (Urdu)", "ur")
)

/**
 * Translations are keyed by the exact English UI string. Any string missing from a
 * language table falls back to English, so HUD tags, model names, and technical
 * identifiers stay intact across locales.
 */
object UiStrings {

    private val HI = mapOf(
        "Jarvis listening..." to "Jarvis sun raha hai...",
        "Jarvis" to "Jarvis",
        "Modules" to "मॉड्यूल",
        "Config" to "सेटिंग्स",
        "JARVIS" to "जार्विस",
        "MODULES" to "मॉड्यूल",
        "CONFIG" to "सेटिंग्स",
        "Close" to "बंद करें",
        "Mic" to "माइक",
        "> LISTENING // BOLIYE BOSS" to "> सुन रहा हूँ // बोलिए बॉस",
        "> LISTENING // BOLIYE BOSS..." to "> सुन रहा हूँ // बोलिए बॉस...",
        "> TAP MIC TO SPEAK" to "> बोलने के लिए माइक दबाएँ",
        "SYSTEM VOICE POPUP" to "सिस्टम वॉइस पॉपअप",
        "Floating Jarvis Orb" to "फ़्लोटिंग Jarvis orb",
        "Clear Terminal" to "टर्मिनल साफ़ करें",
        "CONFIRM BEFORE CONTINUING" to "आगे बढ़ने से पहले पुष्टि करें",
        "APPROVE" to "स्वीकार करें",
        "REJECT" to "अस्वीकार करें",
        "Voice Command" to "वॉइस कमांड",
        "Enter command or speak..." to "कमांड लिखें या बोलें...",
        "Abort" to "रोकें",
        "Execute" to "चलाएँ",
        "READ SCREEN" to "स्क्रीन पढ़ें",
        "BATTERY/TIME" to "बैटरी/समय",
        "YT MUSIC" to "YT संगीत",
        "TORCH ON" to "टॉर्च चालू",
        "SYS / BATTERY" to "सिस्टम / बैटरी",
        "YOUTUBE PLAY" to "YouTube चलाएँ",
        "Screen padho aur batao kya khula hai" to "स्क्रीन पढ़कर बताओ क्या खुला है",
        "Battery aur time check karo" to "बैटरी और समय चेक करो",
        "YouTube par lofi music chalao" to "YouTube पर lofi संगीत चलाओ",
        "Flashlight on karo" to "फ़्लैशलाइट चालू करो",
        "Engage Jarvis" to "Jarvis चालू करें",
        "LOOP: ON" to "लूप: चालू",
        "LOOP: OFF" to "लूप: बंद",
        "SYS VOICE" to "सिस्टम वॉइस",
        "ABORT" to "रोकें",
        "Gemini API Key" to "Gemini API कुंजी",
        "Gemini Model" to "Gemini मॉडल",
        "FETCH ACTIVE GEMINI MODELS" to "सक्रिय Gemini मॉडल लाएँ",
        "Voice Reply (TTS)" to "वॉइस जवाब (TTS)",
        "Gemini TTS Model" to "Gemini TTS मॉडल",
        "VOICE CHARACTER:" to "वॉइस चरित्र:",
        "System Fallback Pitch" to "सिस्टम फ़ॉलबैक पिच",
        "System Fallback Speed" to "सिस्टम फ़ॉलबैक गति",
        "Speech input and spoken replies" to "वॉइस इनपुट और बोलकर जवाब",
        "Custom locale" to "कस्टम लोकेल",
        "Custom locale (BCP-47)" to "कस्टम लोकेल (BCP-47)",
        "Example: fr-CA, es-MX, ta-IN" to "उदाहरण: fr-CA, es-MX, ta-IN",
        "Speech recognition and TTS depend on the language support installed in Android's selected providers. The AI reply follows this language unless you ask for another." to "वॉइस पहचान और TTS Android के चुने गए प्रदाताओं में उपलब्ध भाषा समर्थन पर निर्भर करते हैं। जब तक आप दूसरी भाषा न माँगें, AI जवाब इसी भाषा में देगा।",
        "TEST VOICE" to "वॉइस टेस्ट",
        "STOP" to "रोकें",
        "Completions Endpoint URL" to "Completions एंडपॉइंट URL",
        "Ollama Preset" to "Ollama प्रीसेट",
        "Local Proxy" to "लोकल प्रॉक्सी",
        "Local/Fallback Model" to "लोकल/फ़ॉलबैक मॉडल",
        "Bearer Key (optional)" to "Bearer कुंजी (वैकल्पिक)",
        "Floating Stop Overlay Pill" to "फ़्लोटिंग स्टॉप ओवरले पिल",
        "Max Agent Steps" to "अधिकतम एजेंट स्टेप्स",
        "Enable local wake phrase" to "लोकल वेक फ़्रेज़ चालू करें",
        "Optional, off by default. Wake detection runs on-device with Picovoice Porcupine. " +
            "Say ‘Jarvis’ (or your imported custom phrase), wait for ‘Yes, Boss?’, then speak the command. Android's speech recognizer handles that command and may use network processing. " +
            "Start Jarvis from the main screen to keep the foreground microphone service active." to "वैकल्पिक, डिफ़ॉल्ट रूप से बंद। वेक पहचान डिवाइस पर Picovoice Porcupine से होती है। " +
            "‘Jarvis’ (या आयात किया गया कस्टम फ़्रेज़) बोलें, ‘Yes, Boss?’ का इंतज़ार करें, फिर कमांड बोलें। Android का स्पीच रिकग्नाइज़र उस कमांड को संभालता है और नेटवर्क का उपयोग कर सकता है। " +
            "फ़ोरग्राउंड माइक सेवा चालू रखने के लिए मुख्य स्क्रीन से Jarvis शुरू करें।",
        "Picovoice AccessKey" to "Picovoice AccessKey",
        "Get an AccessKey from console.picovoice.ai. It is stored in this app's local preferences; do not share it." to "console.picovoice.ai से AccessKey लें। यह ऐप की लोकल सेटिंग्स में सहेजी जाती है; इसे साझा न करें।",
        "Custom wake phrase: create a keyword model in Picovoice Console, download its .ppn file, then import it here. Detection stays on-device." to "कस्टम वेक फ़्रेज़: Picovoice Console में कीवर्ड मॉडल बनाएँ, उसकी .ppn फ़ाइल डाउनलोड करें, फिर यहाँ आयात करें। पहचान डिवाइस पर ही होती है।",
        "IMPORT .PPN MODEL" to ".PPN मॉडल आयात करें",
        "USE JARVIS" to "JARVIS इस्तेमाल करें",
        "SAVE CONFIGURATION" to "सेटिंग्स सहेजें",
        "> CONFIGURATION SAVED." to "> सेटिंग्स सहेजी गईं।",
        "UI Language" to "ऐप की भाषा",
        "Follow voice language (Auto)" to "वॉइस भाषा के अनुसार (ऑटो)",
        "STATUS: CONNECTED & READY" to "स्थिति: जुड़ा हुआ और तैयार",
        "STATUS: OFFLINE — Enable 'NexusAgent' in Accessibility" to "स्थिति: बंद — Accessibility में 'NexusAgent' चालू करें",
        "Accessibility" to "Accessibility",
        "Open App Info" to "ऐप जानकारी खोलें",
        "STATUS: ALLOWED — Tap Orb anywhere on phone to talk" to "स्थिति: अनुमति मिली — बोलने के लिए फ़ोन पर कहीं भी Orb दबाएँ",
        "STATUS: DISABLED — Grant overlay permission" to "स्थिति: बंद — ओवरले की अनुमति दें",
        "Hide Floating Orb" to "फ़्लोटिंग Orb छिपाएँ",
        "Show Floating Orb" to "फ़्लोटिंग Orb दिखाएँ",
        "Grant Overlay" to "ओवरले अनुमति दें",
        "Default Assistant" to "डिफ़ॉल्ट असिस्टेंट",
        "Grant Runtime Permissions" to "रनटाइम अनुमतियाँ दें",
        "PURGE" to "सब मिटाएँ",
        "> No stored memory entries." to "> कोई सहेजी हुई मेमोरी नहीं।",
        "Delete Memory" to "मेमोरी हटाएँ",
        "Accessibility access" to "Accessibility एक्सेस",
        "Continue" to "आगे बढ़ें",
        "Cancel" to "रद्द करें",
        "Choose a Porcupine .ppn keyword model file." to "Porcupine की .ppn कीवर्ड मॉडल फ़ाइल चुनें।",
        "Custom wake-word model loaded:" to "कस्टम वेक-वर्ड मॉडल लोड हुआ:",
        "Import failed:" to "आयात विफल:",
        "Built-in Jarvis wake phrase selected." to "बिल्ट-इन Jarvis वेक फ़्रेज़ चुना गया।",
        "Custom model ready:" to "कस्टम मॉडल तैयार:"
    )

    /** Core labels shared by the major Indian languages; anything omitted falls back to English. */
    private val CORE_COMMON = mapOf(
        "JARVIS" to "जार्विस",
        "MODULES" to "मॉड्यूल",
        "CONFIG" to "सेटिंग्स",
        "APPROVE" to "स्वीकार",
        "REJECT" to "अस्वीकार",
        "Abort" to "रोकें",
        "Execute" to "चलाएँ",
        "Enter command or speak..." to "कमांड लिखें या बोलें...",
        "TEST VOICE" to "वॉइस टेस्ट",
        "STOP" to "रोकें",
        "SAVE CONFIGURATION" to "सेटिंग्स सहेजें",
        "UI Language" to "ऐप की भाषा",
        "Continue" to "आगे बढ़ें",
        "Cancel" to "रद्द करें",
        "Grant Overlay" to "ओवरले अनुमति दें",
        "Grant Runtime Permissions" to "रनटाइम अनुमतियाँ दें",
        "Open App Info" to "ऐप जानकारी खोलें"
    )

    private val BN = CORE_COMMON + mapOf(
        "Modules" to "মডিউল",
        "Config" to "সেটিংস",
        "Close" to "বন্ধ করুন",
        "Mic" to "মাইক্রোফোন",
        "Voice Command" to "ভয়েস কমান্ড",
        "Clear Terminal" to "টার্মিনাল পরিষ্কার করুন",
        "Gemini API Key" to "Gemini API কী",
        "Voice Reply (TTS)" to "ভয়েস উত্তর (TTS)",
        "Floating Stop Overlay Pill" to "ভাসমান স্টপ ওভারলে",
        "Enable local wake phrase" to "লোকাল ওয়েক ফ্রেজ চালু করুন",
        "Accessibility" to "অ্যাক্সেসিবিলিটি",
        "Hide Floating Orb" to "ভাসমান Orb লুকান",
        "Show Floating Orb" to "ভাসমান Orb দেখান",
        "Default Assistant" to "ডিফল্ট অ্যাসিস্ট্যান্ট",
        "Delete Memory" to "মেমরি মুছুন",
        "PURGE" to "সব মুছুন",
        "APPROVE" to "অনুমোদন",
        "REJECT" to "প্রত্যাখ্যান"
    )

    private val GU = CORE_COMMON + mapOf(
        "Modules" to "મોડ્યુલ્સ",
        "Config" to "સેટિંગ્સ",
        "Close" to "બંધ કરો",
        "Mic" to "માઇક",
        "Voice Command" to "વોઇસ કમાન્ડ",
        "Clear Terminal" to "ટર્મિનલ સાફ કરો",
        "Gemini API Key" to "Gemini API કી",
        "Voice Reply (TTS)" to "વોઇસ જવાબ (TTS)",
        "Floating Stop Overlay Pill" to "ફ્લોટિંગ સ્ટોપ ઓવરલે",
        "Enable local wake phrase" to "લોકલ વેક ફ્રેઝ ચાલુ કરો",
        "Accessibility" to "ઍક્સેસિબિલિટી",
        "Hide Floating Orb" to "ફ્લોટિંગ Orb છુપાવો",
        "Show Floating Orb" to "ફ્લોટિંગ Orb બતાવો",
        "Default Assistant" to "ડિફોલ્ટ આસિસ્ટન્ટ",
        "Delete Memory" to "મેમરી કાઢી નાખો",
        "PURGE" to "બધું કાઢી નાખો",
        "APPROVE" to "મંજૂર કરો",
        "REJECT" to "નકારો"
    )

    private val KN = CORE_COMMON + mapOf(
        "Modules" to "ಮಾಡ್ಯೂಲ್‌ಗಳು",
        "Config" to "ಸೆಟ್ಟಿಂಗ್‌ಗಳು",
        "Close" to "ಮುಚ್ಚಿ",
        "Mic" to "ಮೈಕ್",
        "Voice Command" to "ಧ್ವನಿ ಆಜ್ಞೆ",
        "Clear Terminal" to "ಟರ್ಮಿನಲ್ ತೆರವುಗೊಳಿಸಿ",
        "Gemini API Key" to "Gemini API ಕೀ",
        "Voice Reply (TTS)" to "ಧ್ವನಿ ಉತ್ತರ (TTS)",
        "Floating Stop Overlay Pill" to "ತೇಲುವ ನಿಲ್ಲಿಸು ಓವರ್‌ಲೇ",
        "Enable local wake phrase" to "ಸ್ಥಳೀಯ ವೇಕ್ ಪದ ಸಕ್ರಿಯಗೊಳಿಸಿ",
        "Accessibility" to "ಪ್ರವೇಶಸಾಧ್ಯತೆ",
        "Hide Floating Orb" to "ತೇಲುವ Orb ಮರೆಮಾಡಿ",
        "Show Floating Orb" to "ತೇಲುವ Orb ತೋರಿಸಿ",
        "Default Assistant" to "ಡಿಫಾಲ್ಟ್ ಸಹಾಯಕ",
        "Delete Memory" to "ಮೆಮರಿ ಅಳಿಸಿ",
        "PURGE" to "ಎಲ್ಲವನ್ನೂ ಅಳಿಸಿ",
        "APPROVE" to "ಅನುಮೋದಿಸಿ",
        "REJECT" to "ತಿರಸ್ಕರಿಸಿ"
    )

    private val ML = CORE_COMMON + mapOf(
        "Modules" to "മൊഡ്യൂളുകൾ",
        "Config" to "ക്രമീകരണങ്ങൾ",
        "Close" to "അടയ്ക്കുക",
        "Mic" to "മൈക്രോഫോൺ",
        "Voice Command" to "ശബ്ദ കമാൻഡ്",
        "Clear Terminal" to "ടെർമിനൽ മായ്ക്കുക",
        "Gemini API Key" to "Gemini API കീ",
        "Voice Reply (TTS)" to "ശബ്ദ മറുപടി (TTS)",
        "Floating Stop Overlay Pill" to "ഫ്ലോറ്റിംഗ് സ്റ്റോപ്പ് ഓവർലേ",
        "Enable local wake phrase" to "ലോക്കൽ വേക്ക് വാക്യം പ്രവർത്തനക്ഷമമാക്കുക",
        "Accessibility" to "ആക്സസിബിലിറ്റി",
        "Hide Floating Orb" to "ഫ്ലോറ്റിംഗ് Orb മറയ്ക്കുക",
        "Show Floating Orb" to "ഫ്ലോറ്റിംഗ് Orb കാണിക്കുക",
        "Default Assistant" to "ഡിഫോൾട്ട് അസിസ്റ്റന്റ്",
        "Delete Memory" to "മെമറി നീക്കം ചെയ്യുക",
        "PURGE" to "എല്ലാം മായ്ക്കുക",
        "APPROVE" to "അംഗീകരിക്കുക",
        "REJECT" to "നിരസിക്കുക"
    )

    private val MR = CORE_COMMON + mapOf(
        "Modules" to "मॉड्यूल्स",
        "Config" to "सेटिंग्ज",
        "Close" to "बंद करा",
        "Mic" to "माईक",
        "Voice Command" to "व्हॉइस कमांड",
        "Clear Terminal" to "टर्मिनल साफ करा",
        "Gemini API Key" to "Gemini API की",
        "Voice Reply (TTS)" to "व्हॉइस उत्तर (TTS)",
        "Floating Stop Overlay Pill" to "फ्लोटिंग स्टॉप ओव्हरले",
        "Enable local wake phrase" to "लोकल वेक फ्रेज सुरू करा",
        "Accessibility" to "अॅक्सेसिबिलिटी",
        "Hide Floating Orb" to "फ्लोटिंग Orb लपवा",
        "Show Floating Orb" to "फ्लोटिंग Orb दाखवा",
        "Default Assistant" to "डिफॉल्ट असिस्टंट",
        "Delete Memory" to "मेमरी हटवा",
        "PURGE" to "सर्व हटवा",
        "APPROVE" to "मंजूर करा",
        "REJECT" to "नाकारा"
    )

    private val PA = CORE_COMMON + mapOf(
        "Modules" to "ਮੋਡਿਊਲ",
        "Config" to "ਸੈਟਿੰਗਾਂ",
        "Close" to "ਬੰਦ ਕਰੋ",
        "Mic" to "ਮਾਈਕ",
        "Voice Command" to "ਵੌਇਸ ਕਮਾਂਡ",
        "Clear Terminal" to "ਟਰਮੀਨਲ ਸਾਫ਼ ਕਰੋ",
        "Gemini API Key" to "Gemini API ਕੁੰਜੀ",
        "Voice Reply (TTS)" to "ਵੌਇਸ ਜਵਾਬ (TTS)",
        "Floating Stop Overlay Pill" to "ਫਲੋਟਿੰਗ ਸਟੌਪ ਓਵਰਲੇ",
        "Enable local wake phrase" to "ਸਥਾਨਕ ਵੇਕ ਵਾਕੰਸ਼ ਚਾਲੂ ਕਰੋ",
        "Accessibility" to "ਪਹੁੰਚਯੋਗਤਾ",
        "Hide Floating Orb" to "ਫਲੋਟਿੰਗ Orb ਲੁਕਾਓ",
        "Show Floating Orb" to "ਫਲੋਟਿੰਗ Orb ਦਿਖਾਓ",
        "Default Assistant" to "ਡਿਫ਼ਾਲਟ ਸਹਾਇਕ",
        "Delete Memory" to "ਮੈਮੋਰੀ ਮਿਟਾਓ",
        "PURGE" to "ਸਭ ਮਿਟਾਓ",
        "APPROVE" to "ਮਨਜ਼ੂਰ ਕਰੋ",
        "REJECT" to "ਰੱਦ ਕਰੋ"
    )

    private val TA = CORE_COMMON + mapOf(
        "Modules" to "தொகுதிகள்",
        "Config" to "அமைப்புகள்",
        "Close" to "மூடு",
        "Mic" to "மைக்",
        "Voice Command" to "குரல் கட்டளை",
        "Clear Terminal" to "டெர்மினலை அழி",
        "Gemini API Key" to "Gemini API விசை",
        "Voice Reply (TTS)" to "குரல் பதில் (TTS)",
        "Floating Stop Overlay Pill" to "மிதக்கும் நிறுத்த மேற்படி",
        "Enable local wake phrase" to "உள்ளூர் விழித்திருக்கும் சொல்லை இயக்கு",
        "Accessibility" to "அணுகல்தன்மை",
        "Hide Floating Orb" to "மிதக்கும் Orb-ஐ மறை",
        "Show Floating Orb" to "மிதக்கும் Orb-ஐ காட்டு",
        "Default Assistant" to "இயல்புநிலை உதவியாளர்",
        "Delete Memory" to "நினைவை நீக்கு",
        "PURGE" to "அனைத்தையும் அழி",
        "APPROVE" to "ஒப்புதல்",
        "REJECT" to "நிராகரி"
    )

    private val TE = CORE_COMMON + mapOf(
        "Modules" to "మాడ్యూళ్లు",
        "Config" to "సెట్టింగ్‌లు",
        "Close" to "మూసివేయి",
        "Mic" to "మైక్",
        "Voice Command" to "వాయిస్ కమాండ్",
        "Clear Terminal" to "టెర్మినల్ క్లియర్ చేయి",
        "Gemini API Key" to "Gemini API కీ",
        "Voice Reply (TTS)" to "వాయిస్ సమాధానం (TTS)",
        "Floating Stop Overlay Pill" to "తేలియాడే స్టాప్ ఓవర్‌లే",
        "Enable local wake phrase" to "స్థానిక వేక్ పదాన్ని ప్రారంభించు",
        "Accessibility" to "యాక్సెసిబిలిటీ",
        "Hide Floating Orb" to "తేలియాడే Orb దాచు",
        "Show Floating Orb" to "తేలియాడే Orb చూపు",
        "Default Assistant" to "డిఫాల్ట్ అసిస్టెంట్",
        "Delete Memory" to "మెమరీ తొలగించు",
        "PURGE" to "అన్నీ తొలగించు",
        "APPROVE" to "ఆమోదించు",
        "REJECT" to "తిరస్కరించు"
    )

    private val UR = CORE_COMMON + mapOf(
        "Modules" to "ماڈیولز",
        "Config" to "ترتیبات",
        "Close" to "بند کریں",
        "Mic" to "مائیک",
        "Voice Command" to "آواز کا حکم",
        "Clear Terminal" to "ٹرمینل صاف کریں",
        "Gemini API Key" to "Gemini API کلید",
        "Voice Reply (TTS)" to "آواز کا جواب (TTS)",
        "Floating Stop Overlay Pill" to "فلوٹنگ اسٹاپ اوورلے",
        "Enable local wake phrase" to "مقامی ویک فریز چالو کریں",
        "Accessibility" to "رسائی",
        "Hide Floating Orb" to "فلوٹنگ Orb چھپائیں",
        "Show Floating Orb" to "فلوٹنگ Orb دکھائیں",
        "Default Assistant" to "ڈیفالٹ اسسٹنٹ",
        "Delete Memory" to "یادداشت حذف کریں",
        "PURGE" to "سب مٹائیں",
        "APPROVE" to "منظور کریں",
        "REJECT" to "مسترد کریں"
    )

    private val TABLES = mapOf(
        "hi" to HI, "bn" to BN, "gu" to GU, "kn" to KN, "ml" to ML,
        "mr" to MR, "pa" to PA, "ta" to TA, "te" to TE, "ur" to UR
    )

    fun effectiveLanguage(uiLanguage: String, voiceLanguage: String): String {
        val explicit = uiLanguage.lowercase()
        if (explicit != "auto") return if (TABLES.containsKey(explicit)) explicit else "en"
        val voiceBase = voiceLanguage.substringBefore('-').lowercase()
        return if (TABLES.containsKey(voiceBase)) voiceBase else "en"
    }

    fun translator(uiLanguage: String, voiceLanguage: String): (String) -> String {
        val table = TABLES[effectiveLanguage(uiLanguage, voiceLanguage)].orEmpty()
        return { key -> table[key] ?: key }
    }
}
