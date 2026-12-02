package ar.com.laclave.player.core.playlist

/** One playlist entry, independent of any playback engine or device UI. */
data class PlaylistItem(
    val title: String,
    val url: String,
    val group: String? = null,
    val tvgId: String? = null,
    val logo: String? = null,
    val durationSeconds: Int? = null,
    val requestHeaders: Map<String, String> = emptyMap(),
)

/** Result reports malformed/unsupported records without discarding valid entries. */
data class PlaylistParseResult(
    val items: List<PlaylistItem>,
    val warnings: List<String>,
)

/** Small, dependency-free extended M3U parser for the shared multiplatform layer. */
object M3uParser {
    private val attributeRegex = Regex("([A-Za-z0-9_-]+)=\"([^\"]*)\"")

    fun parse(text: String): PlaylistParseResult {
        val items = mutableListOf<PlaylistItem>()
        val warnings = mutableListOf<String>()
        var pending: PendingItem? = null
        var currentGroup: String? = null
        var currentHeaders = linkedMapOf<String, String>()

        text.removePrefix("\uFEFF").lineSequence().forEachIndexed { index, raw ->
            val line = raw.trim()
            if (line.isEmpty()) return@forEachIndexed
            when {
                line.startsWith("#EXTINF:", ignoreCase = true) -> {
                    pending = parseExtInf(line.removePrefixIgnoreCase("#EXTINF:"), index + 1, warnings)
                }
                line.startsWith("#EXTGRP:", ignoreCase = true) -> {
                    currentGroup = line.substringAfter(':').trim().takeIf(String::isNotEmpty)
                }
                line.startsWith("#EXTVLCOPT:", ignoreCase = true) -> {
                    val option = line.substringAfter(':').trim()
                    val split = option.indexOf('=')
                    if (split > 0) {
                        val key = option.substring(0, split).trim().lowercase()
                        val value = option.substring(split + 1).trim()
                        val header = when (key) {
                            "http-user-agent" -> "User-Agent"
                            "http-referrer" -> "Referer"
                            "http-origin" -> "Origin"
                            else -> null
                        }
                        if (header != null && value.isNotEmpty()) currentHeaders[header] = value
                    }
                }
                line.startsWith('#') -> Unit // Other M3U directives do not denote media URLs.
                else -> {
                    val item = pending
                    if (item == null) {
                        warnings += "Line ${index + 1}: media URL has no preceding EXTINF entry."
                    } else {
                        items += PlaylistItem(
                            title = item.title,
                            url = line,
                            group = item.group ?: currentGroup,
                            tvgId = item.attributes["tvg-id"],
                            logo = item.attributes["tvg-logo"],
                            durationSeconds = item.duration,
                            requestHeaders = currentHeaders.toMap(),
                        )
                    }
                    pending = null
                    currentGroup = null
                    currentHeaders = linkedMapOf()
                }
            }
        }
        if (pending != null) warnings += "Playlist ends with an EXTINF entry that has no media URL."
        return PlaylistParseResult(items, warnings)
    }

    private fun parseExtInf(value: String, lineNumber: Int, warnings: MutableList<String>): PendingItem {
        val comma = value.indexOf(',')
        if (comma < 0) {
            warnings += "Line $lineNumber: EXTINF entry has no title separator."
            return PendingItem("Untitled", null, null, emptyMap())
        }
        val metadata = value.substring(0, comma).trim()
        val title = value.substring(comma + 1).trim().ifEmpty { "Untitled" }
        val duration = metadata.substringBefore(' ').toIntOrNull()?.takeIf { it >= 0 }
        val attributes = attributeRegex.findAll(metadata).associate { it.groupValues[1].lowercase() to it.groupValues[2] }
        return PendingItem(title, attributes["group-title"], duration, attributes)
    }

    private fun String.removePrefixIgnoreCase(prefix: String): String =
        if (startsWith(prefix, ignoreCase = true)) drop(prefix.length) else this

    private data class PendingItem(
        val title: String,
        val group: String?,
        val duration: Int?,
        val attributes: Map<String, String>,
    )
}
