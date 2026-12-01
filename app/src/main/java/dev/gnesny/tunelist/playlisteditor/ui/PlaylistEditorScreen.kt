package dev.gnesny.tunelist.playlisteditor.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.playlisteditor.presentation.PlaylistEditorEvent
import dev.gnesny.tunelist.playlisteditor.presentation.PlaylistEditorUiState
import dev.gnesny.tunelist.playlisteditor.presentation.PlaylistEditorViewModel
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.ui.components.Artwork

@Composable
fun PlaylistEditorScreen(viewModel: PlaylistEditorViewModel, onClose: () -> Unit, onSaved: (name: String) -> Unit) {
    val state by viewModel.uiStateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val pickCover = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            // Keep access to the picked image after a restart; the picker grants are temporary otherwise.
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.onCoverPicked(uri.toString())
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is PlaylistEditorEvent.Saved -> onSaved(event.name)
                PlaylistEditorEvent.Closed -> onClose()
            }
        }
    }
    BackHandler(onBack = viewModel::onClickBack)

    PlaylistEditorContent(
        state = state,
        onBack = viewModel::onClickBack,
        onPickCover = {
            pickCover.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onNameChange = viewModel::onNameChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onSave = viewModel::onClickSave,
    )

    if (state.isDiscardDialogVisible) {
        AlertDialog(
            onDismissRequest = viewModel::onDiscardDismissed,
            title = { Text(stringResource(R.string.dialog_cancel_creation_title)) },
            text = { Text(stringResource(R.string.dialog_cancel_creation_message)) },
            confirmButton = {
                TextButton(onClick = viewModel::onDiscardConfirmed) { Text(stringResource(R.string.dialog_yes)) }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDiscardDismissed) { Text(stringResource(R.string.dialog_no)) }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistEditorContent(
    state: PlaylistEditorUiState,
    onBack: () -> Unit,
    onPickCover: () -> Unit,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        TopAppBar(
            title = { Text(stringResource(if (state.isEditing) R.string.edit else R.string.new_playlist)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            CoverPicker(coverUri = state.coverUri, onClick = onPickCover)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = state.name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.name_for_album)) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.description,
                onValueChange = onDescriptionChange,
                label = { Text(stringResource(R.string.description_for_album)) },
                minLines = 2,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Button(
            onClick = onSave,
            enabled = state.canSave,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(20.dp)
                .height(56.dp),
        ) {
            Text(stringResource(if (state.isEditing) R.string.save else R.string.create))
        }
    }
}

@Composable
private fun CoverPicker(coverUri: String, onClick: () -> Unit) {
    val outline = MaterialTheme.colorScheme.outline
    val shape = MaterialTheme.shapes.large
    Box(
        modifier = Modifier
            .size(220.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .drawBehind {
                if (coverUri.isEmpty()) {
                    drawRoundRect(
                        color = outline,
                        cornerRadius = CornerRadius(28.dp.toPx()),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 8.dp.toPx())),
                        ),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (coverUri.isEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    Icons.Rounded.AddPhotoAlternate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                )
                Text(
                    text = stringResource(R.string.add_cover),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Artwork(url = coverUri, shape = shape, modifier = Modifier.fillMaxSize())
        }
    }
}

@Preview
@Composable
private fun PlaylistEditorPreview() {
    TunelistTheme {
        Surface {
            PlaylistEditorContent(
                state = PlaylistEditorUiState(name = "Late night drive"),
                onBack = {},
                onPickCover = {},
                onNameChange = {},
                onDescriptionChange = {},
                onSave = {},
            )
        }
    }
}
