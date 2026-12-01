package dev.gnesny.tunelist.search.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.search.presentation.SearchViewModel
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.ui.components.EmptyState
import dev.gnesny.tunelist.ui.components.ScreenTitle
import dev.gnesny.tunelist.ui.components.TrackRow
import dev.gnesny.tunelist.ui.components.TrackRowPlaceholder
import org.koin.androidx.compose.koinViewModel

private const val SHIMMER_ROWS = 8

@Composable
fun SearchScreen(onOpenTrack: (Track) -> Unit, viewModel: SearchViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle(initialValue = SearchScreenUiState(isIdle = true))
    var query by rememberSaveable { mutableStateOf("") }

    SearchScreenContent(
        state = state,
        query = query,
        onQueryChange = {
            query = it
            viewModel.onTextChange(it)
        },
        onClickTrack = {
            viewModel.onClickedTrack(it)
            onOpenTrack(it)
        },
        onClickHistoryClear = viewModel::onClickedBtnClearHistory,
        onClickRetry = viewModel::onClickedRetry,
        onFocusChange = { focused ->
            if (focused && query.isEmpty()) viewModel.showHistoryContent() else if (!focused) viewModel.hideHistory()
        },
    )
}

@Composable
fun SearchScreenContent(
    state: SearchScreenUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onClickTrack: (Track) -> Unit,
    onClickHistoryClear: () -> Unit,
    onClickRetry: () -> Unit,
    onFocusChange: (Boolean) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitle(stringResource(R.string.search))
        SearchField(query = query, onQueryChange = onQueryChange, onFocusChange = onFocusChange)
        AnimatedContent(
            targetState = state,
            contentKey = { it.contentKind() },
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            label = "searchContent",
        ) { target ->
            when (target.contentKind()) {
                SearchContentKind.LOADING -> Column(Modifier.padding(top = 12.dp)) {
                    repeat(SHIMMER_ROWS) { TrackRowPlaceholder() }
                }
                SearchContentKind.PLACEHOLDER -> SearchPlaceholderContent(target.placeholder, onClickRetry)
                SearchContentKind.IDLE -> EmptyState(
                    icon = Icons.Rounded.GraphicEq,
                    title = stringResource(R.string.search_idle_title),
                    subtitle = stringResource(R.string.search_idle_subtitle),
                    modifier = Modifier.padding(top = 48.dp),
                )
                SearchContentKind.TRACKS -> TrackList(target, onClickTrack, onClickHistoryClear)
            }
        }
    }
}

private enum class SearchContentKind { IDLE, LOADING, PLACEHOLDER, TRACKS }

private fun SearchScreenUiState.contentKind() = when {
    isLoading -> SearchContentKind.LOADING
    placeholder != null -> SearchContentKind.PLACEHOLDER
    tracks.isNotEmpty() -> SearchContentKind.TRACKS
    else -> SearchContentKind.IDLE
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, onFocusChange: (Boolean) -> Unit) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .onFocusChanged { onFocusChange(it.isFocused) },
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.clear_query))
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        ),
    )
}

@Composable
private fun SearchPlaceholderContent(placeholder: SearchPlaceholder?, onClickRetry: () -> Unit) {
    val isOffline = placeholder == SearchPlaceholder.NO_CONNECTION
    EmptyState(
        icon = if (isOffline) Icons.Rounded.CloudOff else Icons.Rounded.SearchOff,
        title = stringResource(placeholder?.title ?: R.string.text_for_placeholder_nothing_found),
        subtitle = placeholder?.let { stringResource(it.subtitle) },
        modifier = Modifier.padding(top = 48.dp),
        action = if (isOffline) {
            { FilledTonalButton(onClick = onClickRetry) { Text(stringResource(R.string.text_for_btn_update)) } }
        } else {
            null
        },
    )
}

@Composable
private fun TrackList(state: SearchScreenUiState, onClickTrack: (Track) -> Unit, onClickHistoryClear: () -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp)) {
        if (state.isHistory) {
            item(key = "history_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.history_search).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onClickHistoryClear) { Text(stringResource(R.string.clear_history)) }
                }
            }
        }
        items(state.tracks, key = { it.trackId }) { track ->
            TrackRow(track = track, onClick = onClickTrack, modifier = Modifier.animateItem())
        }
    }
}

@Preview(name = "Search: idle")
@Composable
private fun SearchIdlePreview() {
    TunelistTheme {
        Surface {
            SearchScreenContent(
                state = SearchScreenUiState(isIdle = true),
                query = "",
                onQueryChange = {},
                onClickTrack = {},
                onClickHistoryClear = {},
                onClickRetry = {},
                onFocusChange = {},
            )
        }
    }
}

@Preview(name = "Search: offline")
@Composable
private fun SearchOfflinePreview() {
    TunelistTheme(darkTheme = true) {
        Surface {
            SearchScreenContent(
                state = SearchScreenUiState(placeholder = SearchPlaceholder.NO_CONNECTION),
                query = "bonobo",
                onQueryChange = {},
                onClickTrack = {},
                onClickHistoryClear = {},
                onClickRetry = {},
                onFocusChange = {},
            )
        }
    }
}
