package com.nexus.agent

import com.nexus.agent.data.UiStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UiLocalizationTest {

    @Test
    fun autoFollowsSupportedVoiceLanguage() {
        assertEquals("hi", UiStrings.effectiveLanguage("auto", "hi-IN"))
        assertEquals("bn", UiStrings.effectiveLanguage("auto", "bn-BD"))
        assertEquals("ta", UiStrings.effectiveLanguage("auto", "ta-IN"))
        assertEquals("en", UiStrings.effectiveLanguage("auto", "de-DE"))
    }

    @Test
    fun explicitUiLanguageOverridesVoiceLanguage() {
        assertEquals("hi", UiStrings.effectiveLanguage("hi", "en-IN"))
        assertEquals("en", UiStrings.effectiveLanguage("en", "hi-IN"))
    }

    @Test
    fun translationsAndFallbackWork() {
        val hindi = UiStrings.translator("hi", "en-IN")
        assertEquals("स्वीकार करें", hindi("APPROVE"))
        assertEquals("सेटिंग्स सहेजें", hindi("SAVE CONFIGURATION"))
        // Technical identifiers stay in English even when Hindi is selected.
        assertEquals("// NEXUS_OS v1.10", hindi("// NEXUS_OS v1.10"))

        val punjabi = UiStrings.translator("pa", "en-IN")
        assertEquals("ਮਨਜ਼ੂਰ ਕਰੋ", punjabi("APPROVE"))
        // Untranslated strings fall back to the original English key.
        assertEquals("IMPORT .PPN MODEL", punjabi("IMPORT .PPN MODEL"))

        val english = UiStrings.translator("en", "hi-IN")
        assertTrue(english("APPROVE") == "APPROVE")
    }
}
