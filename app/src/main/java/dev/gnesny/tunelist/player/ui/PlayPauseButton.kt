package dev.gnesny.tunelist.player.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp

private const val LUMINANCE_THRESHOLD = 0.5f
private const val BAR_WIDTH = 0.34f
private const val TRIANGLE_NUDGE = 0.08f

/** Circular play/pause button whose glyph morphs between a triangle and two bars. */
@Composable
fun PlayPauseButton(
    isPlaying: Boolean,
    isReady: Boolean,
    color: Color,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
) {
    val progress by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 500f),
        label = "playPauseMorph",
    )
    val glyphColor = if (color.luminance() > LUMINANCE_THRESHOLD) Color.Black else Color.White
    Surface(
        onClick = onClick,
        enabled = isReady,
        shape = CircleShape,
        color = color,
        modifier = modifier
            .size(size)
            .shadow(elevation = 18.dp, shape = CircleShape, ambientColor = color, spotColor = color)
            .semantics { this.contentDescription = contentDescription },
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isReady) {
                Canvas(Modifier.size(size * 0.36f)) { drawPlayPause(progress, glyphColor) }
            } else {
                CircularProgressIndicator(
                    color = glyphColor,
                    strokeWidth = 3.dp,
                    modifier = Modifier.padding(size * 0.3f),
                )
            }
        }
    }
}

/** progress 0 = play triangle, 1 = pause bars. Each half of the triangle morphs into one bar. */
private fun DrawScope.drawPlayPause(progress: Float, color: Color) {
    val w = size.width
    val h = size.height
    // The triangle looks centred only when nudged right by a few percent of its width.
    val nudge = lerp(w * TRIANGLE_NUDGE, 0f, progress)
    fun point(play: Offset, pause: Offset) =
        Offset(lerp(play.x, pause.x, progress) + nudge, lerp(play.y, pause.y, progress))

    val left = Path().apply {
        moveTo(point(Offset(0f, 0f), Offset(0f, 0f)))
        lineTo(point(Offset(w / 2, h / 4), Offset(w * BAR_WIDTH, 0f)))
        lineTo(point(Offset(w / 2, h * 3 / 4), Offset(w * BAR_WIDTH, h)))
        lineTo(point(Offset(0f, h), Offset(0f, h)))
        close()
    }
    val right = Path().apply {
        moveTo(point(Offset(w / 2, h / 4), Offset(w * (1 - BAR_WIDTH), 0f)))
        lineTo(point(Offset(w, h / 2), Offset(w, 0f)))
        lineTo(point(Offset(w, h / 2), Offset(w, h)))
        lineTo(point(Offset(w / 2, h * 3 / 4), Offset(w * (1 - BAR_WIDTH), h)))
        close()
    }
    drawPath(left, color)
    drawPath(right, color)
}

private fun Path.moveTo(offset: Offset) = moveTo(offset.x, offset.y)

private fun Path.lineTo(offset: Offset) = lineTo(offset.x, offset.y)

@Preview
@Composable
private fun PlayPauseButtonPreview() {
    PlayPauseButton(
        isPlaying = false,
        isReady = true,
        color = Color(0xFFFF6A3D),
        onClick = {},
        contentDescription = "Play",
    )
}
