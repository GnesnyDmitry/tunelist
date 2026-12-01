package dev.gnesny.tunelist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import dev.gnesny.tunelist.theme.TunelistTheme

private const val MOSAIC_SIZE = 4

/** Rounded cover image over a tinted gradient, so loading and missing covers still look intentional. */
@Composable
fun Artwork(
    url: String?,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.small,
    contentDescription: String? = null,
    fallbackIcon: ImageVector = Icons.Rounded.MusicNote,
    iconSize: Dp = 22.dp,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        MaterialTheme.colorScheme.secondaryContainer,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f),
        )
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** Playlist cover: the user's own image, else a 2x2 mosaic of its tracks' artwork. */
@Composable
fun PlaylistCover(
    coverUri: String,
    artworkUrls: List<String>,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    iconSize: Dp = 36.dp,
) {
    when {
        coverUri.isNotBlank() -> Artwork(url = coverUri, modifier = modifier, shape = shape)
        artworkUrls.size >= MOSAIC_SIZE -> Column(modifier.clip(shape)) {
            artworkUrls.take(MOSAIC_SIZE).chunked(2).forEach { row ->
                Row(Modifier.weight(1f)) {
                    row.forEach { url ->
                        Artwork(
                            url = url,
                            shape = RectangleShape,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                        )
                    }
                }
            }
        }
        else -> Artwork(
            url = artworkUrls.firstOrNull(),
            modifier = modifier,
            shape = shape,
            fallbackIcon = Icons.AutoMirrored.Rounded.QueueMusic,
            iconSize = iconSize,
        )
    }
}

@Preview
@Composable
private fun PlaylistCoverPreview() {
    TunelistTheme {
        PlaylistCover(coverUri = "", artworkUrls = emptyList(), modifier = Modifier.size(160.dp))
    }
}
