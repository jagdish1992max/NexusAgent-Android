package com.nexus.agent

import com.nexus.agent.ai.AgentDecision
import com.nexus.agent.ai.AgentPromptAndParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentPromptAndParserTest {

    @Test
    fun parseToolAction_fromMarkdownFence() {
        val raw = """
            ```json
            {
              "thought": "Need to read screen first",
              "action": "get_screen_ui",
              "args": {}
            }
            ```
        """.trimIndent()

        val decision = AgentPromptAndParser.parseDecision(raw, "Gemini")
        assertTrue(decision is AgentDecision.ToolAction)
        val tool = decision as AgentDecision.ToolAction
        assertEquals("get_screen_ui", tool.toolName)
        assertEquals("Need to read screen first", tool.thought)
        assertEquals("Gemini", tool.providerUsed)
    }

    @Test
    fun parseToolAction_withArgsAndNestedBracesInText() {
        val raw = """
            Sure, here is my decision:
            {
              "thought": "Type JSON {test} into box",
              "action": "type_text",
              "args": { "id": 3, "text": "hello {world}" }
            }
            Done.
        """.trimIndent()

        val decision = AgentPromptAndParser.parseDecision(raw, "Local")
        assertTrue(decision is AgentDecision.ToolAction)
        val tool = decision as AgentDecision.ToolAction
        assertEquals("type_text", tool.toolName)
        assertEquals(3, tool.args.getInt("id"))
        assertEquals("hello {world}", tool.args.getString("text"))
    }

    @Test
    fun parseFinishAction() {
        val raw = """
            {
              "thought": "Battery checked",
              "action": "finish",
              "args": { "answer": "Battery 82% hai." }
            }
        """.trimIndent()

        val decision = AgentPromptAndParser.parseDecision(raw, "Gemini")
        assertTrue(decision is AgentDecision.FinalResponse)
        val fin = decision as AgentDecision.FinalResponse
        assertEquals("Battery 82% hai.", fin.message)
    }

    @Test
    fun parsePlainTextFallback() {
        val raw = "Aapka battery 50% hai."
        val decision = AgentPromptAndParser.parseDecision(raw, "Local")
        assertTrue(decision is AgentDecision.FinalResponse)
        assertEquals(raw, (decision as AgentDecision.FinalResponse).message)
    }

    @Test
    fun buildSystemPrompt_includesMemoriesAndAccessibility() {
        val prompt = AgentPromptAndParser.buildSystemPrompt(
            toolCatalogText = "- open_app args={}",
            memories = mapOf("city" to "Delhi"),
            accessibilityEnabled = true
        )
        assertTrue(prompt.contains("Accessibility UI Control enabled: true"))
        assertTrue(prompt.contains("- city: Delhi"))
        assertTrue(prompt.contains("- open_app args={}"))
    }
}
