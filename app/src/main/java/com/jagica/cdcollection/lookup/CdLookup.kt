package com.jagica.cdcollection.lookup

import com.jagica.cdcollection.data.Item
import kotlinx.coroutines.delay
import org.json.JSONObject

/**
 * Barcode → release data from MusicBrainz, cover from the Cover Art Archive.
 * No account or key needed. MusicBrainz allows about one request per second.
 */
object CdLookup {
    suspend fun lookup(code: String): Found? {
        var best: Release? = null
        for (variant in variants(code)) {
            val body = Http.get("https://musicbrainz.org/ws/2/release/?query=barcode:$variant&fmt=json&limit=10")
            best = body?.let { pick(it, variant) }
            if (best != null) break
            delay(1100)
        }
        val r = best ?: return null
        val genre = r.groupId?.let { gid ->
            delay(1100)
            runCatching {
                Http.get("https://musicbrainz.org/ws/2/release-group/$gid?inc=genres&fmt=json")?.let(::topGenre)
            }.getOrNull()
        }.orEmpty()
        // Cover of this exact release, else of the album (release group).
        val cover = "https://coverartarchive.org/release/${r.id}/front-500"
        val alt = r.groupId?.let { "https://coverartarchive.org/release-group/$it/front-500" }
        return Found(r.item.copy(genre = genre), cover, alt)
    }

    /** UPC-A (12 digits) is EAN-13 with a leading 0: MusicBrainz may store either. */
    fun variants(code: String): List<String> = when {
        code.length == 12 -> listOf(code, "0$code")
        code.length == 13 && code.startsWith("0") -> listOf(code, code.drop(1))
        else -> listOf(code)
    }

    data class Release(val id: String, val groupId: String?, val item: Item)

    /** Picks the best release whose barcode matches; null if none. */
    fun pick(body: String, code: String): Release? {
        val arr = JSONObject(body).optJSONArray("releases") ?: return null
        val list = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
        val r = list.filter { it.optString("barcode").filter(Char::isDigit) == code }
            .maxByOrNull { it.optInt("score", 0) } ?: return null

        val credits = r.optJSONArray("artist-credit")
        val artist = buildString {
            if (credits != null) for (i in 0 until credits.length()) {
                val c = credits.optJSONObject(i) ?: continue
                append(c.optString("name").ifBlank { c.optJSONObject("artist")?.optString("name").orEmpty() })
                append(c.optString("joinphrase"))
            }
        }.trim()

        val labels = r.optJSONArray("label-info")
        val labelInfo = labels?.optJSONObject(0)
        val label = labelInfo?.optJSONObject("label")?.optString("name").orEmpty()
        val catNo = labelInfo?.optString("catalog-number").orEmpty()

        val media = r.optJSONArray("media")
        val discs = media?.length() ?: 0
        val mediaFormat = media?.optJSONObject(0)?.optString("format").orEmpty()

        return Release(
            id = r.optString("id"),
            groupId = r.optJSONObject("release-group")?.optString("id")?.ifBlank { null },
            item = Item(
                title = r.optString("title"),
                creator = artist,
                publisher = listOf(label, catNo).filter { it.isNotBlank() }.joinToString(" · "),
                year = Years.of(r.optString("date")),
                format = format(mediaFormat, discs),
                count = r.optInt("track-count", 0).takeIf { it > 0 },
            ),
        )
    }

    fun format(mb: String, discs: Int): String = when {
        mb.contains("Vinyl", ignoreCase = true) -> "Vinyl"
        mb.contains("SACD", ignoreCase = true) -> "SACD"
        mb.contains("DVD", ignoreCase = true) -> "DVD"
        discs > 2 -> "Box set"
        discs == 2 -> "Double CD"
        mb.contains("CD", ignoreCase = true) -> "CD"
        else -> ""
    }

    /** Most voted genre of a release group, capitalised. */
    fun topGenre(body: String): String {
        val arr = JSONObject(body).optJSONArray("genres") ?: return ""
        val best = (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }.maxByOrNull { it.optInt("count", 0) }
        return best?.optString("name").orEmpty().replaceFirstChar { it.titlecase() }
    }
}

/** Year from a date like "1997-05-21" or "1997". */
object Years {
    fun of(s: String?): Int? = s?.let { Regex("""\b(1[89]\d\d|20\d\d)\b""").find(it)?.value?.toInt() }
}
