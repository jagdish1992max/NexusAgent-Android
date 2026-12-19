package com.nexus.agent

import com.nexus.agent.voice.GeminiTtsClient
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class GeminiTtsClientTest {

    private val client = GeminiTtsClient()

    @Test
    fun parseAudioBytes_rawPcmWithMimeRate() {
        val pcm = byteArrayOf(1, 2, 3, 4)
        val clip = client.parseAudioBytes(pcm, "audio/L16;codec=pcm;rate=24000")
        assertEquals(24000, clip.sampleRateHz)
        assertArrayEquals(pcm, clip.pcmBytes)
    }

    @Test
    fun parseAudioBytes_stripsWavHeaderAndReadsSampleRate() {
        val header = ByteArray(44)
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        // 22050 = 0x00005622 little-endian at bytes 24..27
        header[24] = 0x22
        header[25] = 0x56
        header[26] = 0x00
        header[27] = 0x00
        val payload = byteArrayOf(10, 20, 30, 40)
        val clip = client.parseAudioBytes(header + payload, "audio/wav")
        assertEquals(22050, clip.sampleRateHz)
        assertArrayEquals(payload, clip.pcmBytes)
    }
}
