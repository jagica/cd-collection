package com.jagica.cdcollection

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.jagica.cdcollection.data.Item
import com.jagica.cdcollection.lookup.CdLookup
import com.jagica.cdcollection.lookup.Found

/** Everything that differs between the CD app and the books app. */
object Kind {
    const val APP = "CD Collection"
    const val FILE_PREFIX = "cds"
    const val ONE = "CD"
    const val MANY = "CDs"
    const val One = "CD"
    const val Many = "CDs"
    const val CREATOR = "Artist"
    const val PUBLISHER = "Label"
    const val CODE = "Barcode"
    const val COUNT = "Tracks"
    const val SEARCH_HINT = "Search title, artist, label, genre…"

    const val SHELF = "Rack"
    const val SHELF_EXAMPLE = "CD tower"
    const val ROW = "Row"
    const val ROWS = "Rows"
    const val COLS = "CDs per row"
    const val DEFAULT_ROWS = 10
    const val DEFAULT_COLS = 20

    /** Size of one place in the rack grid (dp): a CD case seen from the side. */
    const val CELL_W = 30
    const val CELL_H = 52

    val FORMATS = listOf("CD", "Double CD", "Box set", "SACD", "Vinyl", "DVD")

    val icon: ImageVector get() = Icons.Filled.Album
    val primary = Color(0xFF3E3A7A)
    val primaryLight = Color(0xFFE0DEF5)

    /** Short text on a spine in the rack grid: the artist, else the title. */
    fun spine(i: Item): String =
        i.creator.removePrefix("The ").ifBlank { i.title }.take(8)

    suspend fun lookup(code: String): Found? = CdLookup.lookup(code)
}
