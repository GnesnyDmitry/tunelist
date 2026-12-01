package dev.gnesny.tunelist.compose

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.gnesny.tunelist.R
import dev.gnesny.tunelist.theme.CustomTheme

@Composable
fun Placeholder(isVisible: Boolean, placeholder: Int, @StringRes placeholderText: Int) {
    if (isVisible) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(placeholder),
                    contentDescription = stringResource(R.string.placeholder),
                )
                Text(
                    style = CustomTheme.typography.secondSmall,
                    color = CustomTheme.colors.text,
                    text = stringResource(placeholderText),
                )
            }
        }
    }
}
