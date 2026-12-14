package com.xavierclavel.bankable.wrapped

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.xavierclavel.bankable.model.WrappedDto
import com.xavierclavel.bankable.resources.Res
import com.xavierclavel.bankable.resources.cd_close
import com.xavierclavel.bankable.resources.wrapped_error
import com.xavierclavel.bankable.ui.theme.Mint
import com.xavierclavel.bankable.ui.theme.NightTextSecondary
import com.xavierclavel.bankable.ui.theme.WrappedDeep
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

// How long each card stays on screen before the story moves on.
private const val CARD_MILLIS = 6_000

/** Full-screen story of the Wrapped loaded by [WrappedViewModel.prepare]. */
@Composable
fun WrappedScreen(viewModel: WrappedViewModel, navController: NavController) {
    val wrapped = viewModel.wrapped
    Box(
        modifier = Modifier.fillMaxSize().background(WrappedDeep),
        contentAlignment = Alignment.Center,
    ) {
        when {
            wrapped != null -> StoryPlayer(wrapped, onClose = { navController.popBackStack() })
            viewModel.isLoading -> CircularProgressIndicator(color = Mint)
            else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(Res.string.wrapped_error),
                    color = NightTextSecondary,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(16.dp))
                CloseButton(onClick = { navController.popBackStack() })
            }
        }
    }
}

/**
 * Plays the cards one after the other. A tap on the right two thirds moves forward, on
 * the left third back; holding pauses. The last card stays until closed.
 */
@Composable
private fun StoryPlayer(wrapped: WrappedDto, onClose: () -> Unit) {
    val cards = remember(wrapped) { wrappedCards(wrapped) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var paused by remember { mutableStateOf(false) }
    // Bumped to replay the current card from the start (going back from the first one).
    var restart by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(0f) }
    var playing by remember { mutableIntStateOf(-1) }

    LaunchedEffect(index, paused, restart) {
        if (playing != index) {
            progress.snapTo(0f)
            playing = index
        }
        if (paused) return@LaunchedEffect
        val remaining = ((1f - progress.value) * CARD_MILLIS).roundToInt()
        progress.animateTo(1f, tween(remaining, easing = LinearEasing))
        if (index < cards.lastIndex) index++
    }

    fun next() {
        if (index < cards.lastIndex) index++
    }

    fun previous() {
        if (index > 0) index-- else {
            playing = -1
            restart++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(cards) {
                detectTapGestures(
                    onPress = {
                        paused = true
                        tryAwaitRelease()
                        paused = false
                    },
                    onTap = { offset -> if (offset.x < size.width / 3f) previous() else next() },
                )
            },
    ) {
        AnimatedContent(
            targetState = index,
            transitionSpec = {
                (fadeIn(tween(350)) + scaleIn(tween(350), initialScale = 0.96f)) togetherWith fadeOut(tween(200))
            },
            label = "wrapped-card",
        ) { i ->
            WrappedCardView(card = cards[i], wrapped = wrapped, cardIndex = i)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            StoryProgress(count = cards.size, index = index, progress = progress.value)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                CloseButton(onClick = onClose)
            }
        }
    }
}

@Composable
private fun StoryProgress(count: Int, index: Int, progress: Float) {
    Row(
        modifier = Modifier.fillMaxWidth().height(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(count) { i ->
            val fill = when {
                i < index -> 1f
                i == index -> progress
                else -> 0f
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.3f)),
            ) {
                if (fill > 0f) {
                    Box(Modifier.fillMaxWidth(fill).fillMaxHeight().background(Color.White))
                }
            }
        }
    }
}

@Composable
private fun CloseButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.25f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Default.Close, contentDescription = stringResource(Res.string.cd_close), tint = Color.White)
    }
}
