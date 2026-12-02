package ar.com.laclave.player.core.playlist

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class M3uParserTest {
    @Test
    fun parsesExtendedM3uMetadataAndGroups() {
        val playlist = """
            #EXTM3U
            #EXTINF:-1 tvg-id="news.one" tvg-logo="https://example.test/logo.png" group-title="News",Canal Uno
            https://streams.example.test/live/one.m3u8
        """.trimIndent()

        val result = M3uParser.parse(playlist)
        assertEquals(1, result.items.size)
        assertEquals("Canal Uno", result.items.single().title)
        assertEquals("News", result.items.single().group)
        assertEquals("news.one", result.items.single().tvgId)
        assertEquals("https://example.test/logo.png", result.items.single().logo)
        assertTrue(result.warnings.isEmpty())
    }

    @Test
    fun parsesRequestHeadersAndKeepsValidRowsWhenOneIsMalformed() {
        val playlist = """
            #EXTM3U
            https://orphan.example.test/stream.m3u8
            #EXTINF:-1,Protected channel
            #EXTVLCOPT:http-user-agent=ClavePlayer/0.1
            #EXTVLCOPT:http-referrer=https://provider.example.test/
            https://streams.example.test/protected.m3u8
        """.trimIndent()

        val result = M3uParser.parse(playlist)
        assertEquals(1, result.items.size)
        assertEquals("Protected channel", result.items.single().title)
        assertEquals("ClavePlayer/0.1", result.items.single().requestHeaders["User-Agent"])
        assertEquals("https://provider.example.test/", result.items.single().requestHeaders["Referer"])
        assertEquals(1, result.warnings.size)
    }

    @Test
    fun reportsMissingMediaUrlAndHandlesBom() {
        val result = M3uParser.parse("\uFEFF#EXTM3U\n#EXTINF:-1,No stream")
        assertTrue(result.items.isEmpty())
        assertEquals(1, result.warnings.size)
    }
}
