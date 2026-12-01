package dev.gnesny.tunelist.settings.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.settings.presentation.SettingsViewModel
import dev.gnesny.tunelist.theme.DarkColors
import dev.gnesny.tunelist.theme.LightColors
import dev.gnesny.tunelist.theme.TunelistTheme
import dev.gnesny.tunelist.ui.components.ScreenTitle
import org.koin.androidx.compose.koinViewModel

private const val THEME_PREVIEW_ROWS = 5

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = koinViewModel()) {
    val isDarkTheme by viewModel.themeStateFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current

    SettingsScreenContent(
        isDarkTheme = isDarkTheme,
        onThemeSelect = viewModel::changeTheme,
        onShareApp = { shareApp(context) },
        onContactSupport = { contactSupport(context) },
        onOpenTerms = { openTerms(context) },
    )
}

@Composable
fun SettingsScreenContent(
    isDarkTheme: Boolean,
    onThemeSelect: (isDark: Boolean) -> Unit,
    onShareApp: () -> Unit,
    onContactSupport: () -> Unit,
    onOpenTerms: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenTitle(stringResource(R.string.settings))
        SectionLabel(stringResource(R.string.appearance))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ThemeTile(
                label = stringResource(R.string.theme_light),
                scheme = LightColors,
                selected = !isDarkTheme,
                onClick = { onThemeSelect(false) },
                modifier = Modifier.weight(1f),
            )
            ThemeTile(
                label = stringResource(R.string.theme_night),
                scheme = DarkColors,
                selected = isDarkTheme,
                onClick = { onThemeSelect(true) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(28.dp))
        SectionLabel(stringResource(R.string.about))
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            Column {
                SettingsRow(Icons.Rounded.Share, stringResource(R.string.share_app), onShareApp)
                HorizontalDivider(Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRow(Icons.Rounded.MailOutline, stringResource(R.string.support_message), onContactSupport)
                HorizontalDivider(Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRow(Icons.Rounded.Description, stringResource(R.string.therms_use), onOpenTerms)
            }
        }
        Text(
            text = stringResource(R.string.settings_footer),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 32.dp),
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 24.dp, bottom = 10.dp),
    )
}

/** A miniature of the app drawn in the given palette, so the choice is visual rather than a bare switch. */
@Composable
private fun ThemeTile(
    label: String,
    scheme: ColorScheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        label = "themeTileBorder",
    )
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            onClick = onClick,
            shape = MaterialTheme.shapes.medium,
            color = scheme.background,
            border = BorderStroke(if (selected) 2.5.dp else 1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.82f),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth(0.55f)
                        .height(10.dp)
                        .background(scheme.onBackground, CircleShape),
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(scheme.surfaceContainerHigh, CircleShape),
                )
                repeat(THEME_PREVIEW_ROWS) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            Modifier
                                .size(18.dp)
                                .background(
                                    if (it == 0) scheme.primary else scheme.secondaryContainer,
                                    RoundedCornerShape(5.dp),
                                ),
                        )
                        Box(
                            Modifier
                                .fillMaxWidth(if (it % 2 == 1) 0.5f else 0.75f)
                                .height(6.dp)
                                .background(scheme.onSurfaceVariant.copy(alpha = 0.5f), CircleShape),
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (selected) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Icon(
            Icons.AutoMirrored.Rounded.ArrowForwardIos,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
        )
    }
}

private fun shareApp(context: Context) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_app_text))
    }
    context.startActivity(Intent.createChooser(intent, context.getString(R.string.share_app)))
}

private fun contactSupport(context: Context) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:")
        putExtra(Intent.EXTRA_EMAIL, arrayOf(context.getString(R.string.support_email)))
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.support_subject))
        putExtra(Intent.EXTRA_TEXT, context.getString(R.string.support_body))
    }
    runCatching { context.startActivity(intent) }
        .onFailure { Toast.makeText(context, R.string.no_email_client, Toast.LENGTH_SHORT).show() }
}

private fun openTerms(context: Context) {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.url))))
}

@Preview
@Composable
private fun SettingsPreview() {
    TunelistTheme {
        Surface {
            SettingsScreenContent(
                isDarkTheme = false,
                onThemeSelect = {},
                onShareApp = {},
                onContactSupport = {},
                onOpenTerms = {},
            )
        }
    }
}
