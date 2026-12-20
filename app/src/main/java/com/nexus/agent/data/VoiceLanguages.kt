package com.nexus.agent.data

data class VoiceLanguageOption(val label: String, val tag: String)

/** Common speech locales; Android providers may support additional locale tags. */
val VOICE_LANGUAGE_OPTIONS = listOf(
    VoiceLanguageOption("Arabic (Saudi Arabia)", "ar-SA"),
    VoiceLanguageOption("Bengali (Bangladesh)", "bn-BD"),
    VoiceLanguageOption("Bengali (India)", "bn-IN"),
    VoiceLanguageOption("Chinese (Simplified)", "zh-CN"),
    VoiceLanguageOption("Chinese (Traditional)", "zh-TW"),
    VoiceLanguageOption("Dutch", "nl-NL"),
    VoiceLanguageOption("English (Australia)", "en-AU"),
    VoiceLanguageOption("English (India)", "en-IN"),
    VoiceLanguageOption("English (United Kingdom)", "en-GB"),
    VoiceLanguageOption("English (United States)", "en-US"),
    VoiceLanguageOption("Filipino", "fil-PH"),
    VoiceLanguageOption("French", "fr-FR"),
    VoiceLanguageOption("German", "de-DE"),
    VoiceLanguageOption("Gujarati (India)", "gu-IN"),
    VoiceLanguageOption("Hindi (India)", "hi-IN"),
    VoiceLanguageOption("Indonesian", "id-ID"),
    VoiceLanguageOption("Italian", "it-IT"),
    VoiceLanguageOption("Japanese", "ja-JP"),
    VoiceLanguageOption("Kannada (India)", "kn-IN"),
    VoiceLanguageOption("Korean", "ko-KR"),
    VoiceLanguageOption("Malayalam (India)", "ml-IN"),
    VoiceLanguageOption("Marathi (India)", "mr-IN"),
    VoiceLanguageOption("Punjabi (India)", "pa-IN"),
    VoiceLanguageOption("Portuguese (Brazil)", "pt-BR"),
    VoiceLanguageOption("Russian", "ru-RU"),
    VoiceLanguageOption("Spanish (Spain)", "es-ES"),
    VoiceLanguageOption("Spanish (Mexico)", "es-MX"),
    VoiceLanguageOption("Swahili (Kenya)", "sw-KE"),
    VoiceLanguageOption("Tamil (India)", "ta-IN"),
    VoiceLanguageOption("Telugu (India)", "te-IN"),
    VoiceLanguageOption("Thai", "th-TH"),
    VoiceLanguageOption("Turkish", "tr-TR"),
    VoiceLanguageOption("Urdu (Pakistan)", "ur-PK"),
    VoiceLanguageOption("Vietnamese", "vi-VN")
)
