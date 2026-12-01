package dev.gnesny.tunelist.player.ui

import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val PALETTE_SAMPLE_PX = 128

/**
 * Extracts an accent colour from the cover art with androidx.palette, or null until it is ready.
 * Coil serves the image from its cache, so this costs no extra network request.
 */
@Composable
fun rememberArtworkAccent(url: String, isDarkTheme: Boolean): Color? {
    val context = LocalContext.current
    var accent by remember(url, isDarkTheme) { mutableStateOf<Color?>(null) }
    LaunchedEffect(url, isDarkTheme) {
        val request = ImageRequest.Builder(context)
            .data(url)
            .size(PALETTE_SAMPLE_PX)
            .allowHardware(false)
            .build()
        val bitmap = ((context.imageLoader.execute(request) as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
            ?: return@LaunchedEffect
        val palette = withContext(Dispatchers.Default) { Palette.from(bitmap).generate() }
        val swatch = if (isDarkTheme) {
            palette.vibrantSwatch ?: palette.lightVibrantSwatch ?: palette.dominantSwatch
        } else {
            palette.vibrantSwatch ?: palette.darkVibrantSwatch ?: palette.dominantSwatch
        }
        accent = swatch?.rgb?.let(::Color)
    }
    return accent
}
