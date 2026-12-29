package com.ayproject.xiaorobotphone.agent

import com.ayproject.xiaorobotphone.ui.SpeechInput
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PrivacyTest {
    @Test fun voiceDiagnosticsOnlyCarrySourceAndLength() {
        val transcript = "private phrase 123"
        for (source in SpeechInput.entries) {
            assertEquals("speech source=$source len=18", source.diagnostic(transcript.length))
        }
    }

    @Test fun lookupRequiresConsentAndARelevantTextOnlyPrompt() = runBlocking {
        val calls = mutableListOf<String>()
        val lookup: suspend (String, Boolean) -> String? = { text, _ -> calls.add(text); "result" }
        val question = "weather today"
        assertNull(webContext(question, true, LlmConfig().webSearchEnabled, false, lookup))
        assertNull(webContext(question, true, true, true, lookup))
        assertNull(webContext("stop", true, true, false, lookup))
        assertNull(webContext("挥手", false, true, false, lookup))
        assertTrue(calls.isEmpty())
        assertEquals("result", webContext(question, true, true, false, lookup))
        assertEquals(listOf(question), calls)
    }
}
