package com.xavierclavel.bankable.wrapped

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.xavierclavel.bankable.ui.theme.Mint
import com.xavierclavel.bankable.ui.theme.WrappedOrange
import com.xavierclavel.bankable.ui.theme.WrappedPink
import com.xavierclavel.bankable.ui.theme.WrappedYellow
import kotlin.math.sin
import kotlin.random.Random

private const val PIECES = 70
private val confettiColors = listOf(Mint, WrappedYellow, WrappedPink, WrappedOrange, Color.White)

private class Piece(
    val x: Float,
    val phase: Float,
    val speed: Float,
    val sway: Float,
    val size: Float,
    val spin: Float,
    val color: Color,
)

/** Paper confetti falling in a loop behind a card. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val pieces = remember {
        val random = Random(42)
        List(PIECES) {
            Piece(
                x = random.nextFloat(),
                phase = random.nextFloat(),
                speed = 0.6f + random.nextFloat() * 0.8f,
                sway = 10f + random.nextFloat() * 30f,
                size = 8f + random.nextFloat() * 10f,
                spin = 180f + random.nextFloat() * 540f,
                color = confettiColors[random.nextInt(confettiColors.size)],
            )
        }
    }
    val time by rememberInfiniteTransition(label = "confetti").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6_000, easing = LinearEasing)),
        label = "confetti-time",
    )
    Canvas(modifier) {
        pieces.forEach { piece ->
            val progress = (piece.phase + time * piece.speed) % 1f
            val y = progress * (size.height + 40f) - 20f
            val x = piece.x * size.width + sin((progress * 6f + piece.phase * 10f).toDouble()).toFloat() * piece.sway
            rotate(degrees = progress * piece.spin, pivot = Offset(x, y)) {
                drawRect(
                    color = piece.color.copy(alpha = 0.85f),
                    topLeft = Offset(x - piece.size / 2, y - piece.size / 4),
                    size = Size(piece.size, piece.size / 2),
                )
            }
        }
    }
}
