package dev.gnesny.tunelist.media.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.ui.components.ScreenTitle
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(onOpenTrack: (Track) -> Unit, onOpenPlaylist: (Long) -> Unit, onCreatePlaylist: () -> Unit) {
    val tabs = listOf(stringResource(R.string.favorites_tracks), stringResource(R.string.playlists))
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle(stringResource(R.string.media))
        SegmentedTabs(
            titles = tabs,
            selectedPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction,
            onSelect = { scope.launch { pagerState.animateScrollToPage(it) } },
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { page ->
            when (page) {
                0 -> FavoriteTracksTab(onOpenTrack)
                else -> PlaylistsTab(onOpenPlaylist, onCreatePlaylist)
            }
        }
    }
}

/** Pill-shaped switcher whose indicator follows the pager while it is being dragged. */
@Composable
fun SegmentedTabs(titles: List<String>, selectedPosition: Float, onSelect: (Int) -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(4.dp),
    ) {
        val tabWidth = maxWidth / titles.size
        Box(
            modifier = Modifier
                .offset(x = tabWidth * selectedPosition)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
        )
        Row(modifier = Modifier.fillMaxSize()) {
            titles.forEachIndexed { index, title ->
                val selected = index == selectedPosition.roundToInt()
                val color by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "tabColor",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = title, style = MaterialTheme.typography.labelLarge, color = color)
                }
            }
        }
    }
}

@Preview
@Composable
private fun SegmentedTabsPreview() {
    TunelistTheme {
        Surface { SegmentedTabs(titles = listOf("Favorites", "Playlists"), selectedPosition = 0.3f, onSelect = {}) }
    }
}
