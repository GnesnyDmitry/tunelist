package dev.gnesny.tunelist.util

import java.text.SimpleDateFormat
import java.util.Locale

fun Int.getTimeFormat(): String {
    return SimpleDateFormat("mm:ss", Locale.getDefault()).format(this)
}

/** iTunes artwork URLs end with the size, e.g. `.../100x100bb.jpg`; ask the CDN for a sharper one. */
fun String.withArtworkSize(px: Int): String = replaceAfterLast('/', "${px}x${px}bb.jpg")
