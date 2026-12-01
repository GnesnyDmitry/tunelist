package dev.gnesny.tunelist.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.util.getTimeFormat
import dev.gnesny.tunelist.util.withArtworkSize

private const val LIST_ARTWORK_PX = 200

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrackRow(
    track: Track,
    onClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: ((Track) -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onClick(track) },
                onLongClick = onLongClick?.let { { it(track) } },
            )
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Artwork(
            url = track.artworkUrl100.withArtworkSize(LIST_ARTWORK_PX),
            contentDescription = track.collectionName,
            modifier = Modifier.size(56.dp),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = track.trackName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${track.artistName}  ·  ${track.trackTimeMillis.getTimeFormat()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        trailing?.invoke()
    }
}

@Preview
@Composable
private fun TrackRowPreview() {
    TunelistTheme {
        Surface {
            TrackRow(
                track = Track(
                    trackId = 1L,
                    trackName = "Night Swim",
                    artistName = "Bonobo",
                    trackTimeMillis = 241_000,
                    artworkUrl100 = "",
                    collectionName = "Fragments",
                    releaseDate = "2022-01-14",
                    primaryGenreName = "Electronic",
                    country = "USA",
                    previewUrl = null,
                ),
                onClick = {},
            )
        }
    }
}
