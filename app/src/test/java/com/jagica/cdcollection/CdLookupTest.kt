package com.jagica.cdcollection

import com.jagica.cdcollection.lookup.CdLookup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CdLookupTest {
    private val body = """
        {"count": 2, "releases": [
          {"id": "other", "score": 100, "title": "Wrong", "barcode": "1111111111116"},
          {"id": "abc-123", "score": 98, "title": "OK Computer", "barcode": "724385522925",
           "date": "1997-05-21",
           "artist-credit": [{"name": "Radiohead", "joinphrase": ""}],
           "release-group": {"id": "rg-1", "primary-type": "Album"},
           "label-info": [{"catalog-number": "7243 8 55229 2 5", "label": {"name": "Parlophone"}}],
           "track-count": 12,
           "media": [{"format": "CD", "track-count": 12}]}
        ]}
    """.trimIndent()

    @Test fun pickMatchingBarcode() {
        val r = CdLookup.pick(body, "724385522925")!!
        assertEquals("abc-123", r.id)
        assertEquals("rg-1", r.groupId)
        assertEquals("OK Computer", r.item.title)
        assertEquals("Radiohead", r.item.creator)
        assertEquals("Parlophone · 7243 8 55229 2 5", r.item.publisher)
        assertEquals(1997, r.item.year)
        assertEquals(12, r.item.count)
        assertEquals("CD", r.item.format)
    }

    @Test fun noMatch() {
        assertNull(CdLookup.pick(body, "5099902987620"))
        assertNull(CdLookup.pick("""{"releases": []}""", "5099902987620"))
    }

    @Test fun jointArtists() {
        val b = """{"releases": [{"id": "x", "score": 100, "title": "T", "barcode": "5099902987620",
            "artist-credit": [{"name": "Simon", "joinphrase": " & "}, {"name": "Garfunkel"}],
            "media": [{"format": "CD"}, {"format": "CD"}]}]}"""
        val r = CdLookup.pick(b, "5099902987620")!!
        assertEquals("Simon & Garfunkel", r.item.creator)
        assertEquals("Double CD", r.item.format)
    }

    @Test fun variants() {
        assertEquals(listOf("724385522925", "0724385522925"), CdLookup.variants("724385522925"))
        assertEquals(listOf("0724385522925", "724385522925"), CdLookup.variants("0724385522925"))
        assertEquals(listOf("5099902987620"), CdLookup.variants("5099902987620"))
    }

    @Test fun genre() {
        assertEquals("Alternative rock", CdLookup.topGenre(
            """{"genres": [{"name": "rock", "count": 3}, {"name": "alternative rock", "count": 9}]}"""
        ))
        assertEquals("", CdLookup.topGenre("""{"genres": []}"""))
    }
}
