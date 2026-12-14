package com.xavierclavel.bankable.wrapped

import com.xavierclavel.bankable.resources.Res
import com.xavierclavel.bankable.resources.persona_balanced
import com.xavierclavel.bankable.resources.persona_balanced_body
import com.xavierclavel.bankable.resources.persona_category_lover
import com.xavierclavel.bankable.resources.persona_category_lover_body
import com.xavierclavel.bankable.resources.persona_minimalist
import com.xavierclavel.bankable.resources.persona_minimalist_body
import com.xavierclavel.bankable.resources.persona_regular
import com.xavierclavel.bankable.resources.persona_regular_body
import com.xavierclavel.bankable.resources.persona_saver
import com.xavierclavel.bankable.resources.persona_saver_body
import com.xavierclavel.bankable.resources.weekday_1
import com.xavierclavel.bankable.resources.weekday_2
import com.xavierclavel.bankable.resources.weekday_3
import com.xavierclavel.bankable.resources.weekday_4
import com.xavierclavel.bankable.resources.weekday_5
import com.xavierclavel.bankable.resources.weekday_6
import com.xavierclavel.bankable.resources.weekday_7
import com.xavierclavel.bankable.resources.wrapped_biggest_body
import com.xavierclavel.bankable.resources.wrapped_biggest_overline
import com.xavierclavel.bankable.resources.wrapped_days
import com.xavierclavel.bankable.resources.wrapped_go_to_place_overline
import com.xavierclavel.bankable.resources.wrapped_go_to_place_total
import com.xavierclavel.bankable.resources.wrapped_intro_body
import com.xavierclavel.bankable.resources.wrapped_intro_overline
import com.xavierclavel.bankable.resources.wrapped_intro_partial
import com.xavierclavel.bankable.resources.wrapped_money_in
import com.xavierclavel.bankable.resources.wrapped_money_out
import com.xavierclavel.bankable.resources.wrapped_money_overline
import com.xavierclavel.bankable.resources.wrapped_new_body
import com.xavierclavel.bankable.resources.wrapped_new_overline
import com.xavierclavel.bankable.resources.wrapped_obsession_body
import com.xavierclavel.bankable.resources.wrapped_obsession_overline
import com.xavierclavel.bankable.resources.wrapped_overspent_body
import com.xavierclavel.bankable.resources.wrapped_persona_overline
import com.xavierclavel.bankable.resources.wrapped_rhythm_overline
import com.xavierclavel.bankable.resources.wrapped_rhythm_priciest
import com.xavierclavel.bankable.resources.wrapped_rhythm_thriftiest
import com.xavierclavel.bankable.resources.wrapped_rhythm_weekday
import com.xavierclavel.bankable.resources.wrapped_saved_body
import com.xavierclavel.bankable.resources.wrapped_saved_overline
import com.xavierclavel.bankable.resources.wrapped_saved_previous
import com.xavierclavel.bankable.resources.wrapped_streak_body
import com.xavierclavel.bankable.resources.wrapped_streak_overline
import com.xavierclavel.bankable.resources.wrapped_tag_body
import com.xavierclavel.bankable.resources.wrapped_tag_overline
import com.xavierclavel.bankable.resources.wrapped_top_category_body
import com.xavierclavel.bankable.resources.wrapped_top_category_overline
import com.xavierclavel.bankable.resources.wrapped_top_subcategories_overline
import com.xavierclavel.bankable.resources.wrapped_visits
import com.xavierclavel.bankable.resources.wrapped_wealth_body
import com.xavierclavel.bankable.resources.wrapped_wealth_contributions
import com.xavierclavel.bankable.resources.wrapped_wealth_growth
import com.xavierclavel.bankable.resources.wrapped_wealth_overline
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xavierclavel.bankable.constants.colorHexByName
import com.xavierclavel.bankable.constants.formatRoundedAmount
import com.xavierclavel.bankable.constants.iconByName
import com.xavierclavel.bankable.model.WrappedCategoryDto
import com.xavierclavel.bankable.model.WrappedDto
import com.xavierclavel.bankable.model.WrappedPersonaDto
import com.xavierclavel.bankable.platform.LocalAppLocale
import com.xavierclavel.bankable.platform.platformFormatInteger
import com.xavierclavel.bankable.platform.platformFormatMonthYear
import com.xavierclavel.bankable.ui.ShareBar
import com.xavierclavel.bankable.ui.theme.Mint
import com.xavierclavel.bankable.ui.theme.TransferBlue
import com.xavierclavel.bankable.ui.theme.WrappedDeep
import com.xavierclavel.bankable.ui.theme.WrappedOrange
import com.xavierclavel.bankable.ui.theme.WrappedPink
import com.xavierclavel.bankable.ui.theme.WrappedViolet
import com.xavierclavel.bankable.ui.theme.WrappedYellow
import com.xavierclavel.bankable.util.formatIsoDateLong
import com.xavierclavel.bankable.util.formatIsoDateShort
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToLong

// Each card gets its own gradient, cycling through these.
private val backgrounds = listOf(
    listOf(WrappedViolet, WrappedDeep),
    listOf(WrappedPink, WrappedViolet),
    listOf(WrappedOrange, WrappedPink),
    listOf(Color(0xFF1FA67A), WrappedDeep),
    listOf(TransferBlue, WrappedViolet),
    listOf(WrappedYellow, WrappedOrange),
)

// Text on the yellow-to-orange gradient reads better dark.
private fun contentColorFor(colors: List<Color>): Color =
    if (colors.first() == WrappedYellow) WrappedDeep else Color.White

@Composable
fun WrappedCardView(card: WrappedCard, wrapped: WrappedDto, cardIndex: Int) {
    val colors = backgrounds[cardIndex % backgrounds.size]
    val content = contentColorFor(colors)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(colors)),
    ) {
        if (card == WrappedCard.INTRO || card == WrappedCard.PERSONA) Confetti(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 28.dp, end = 28.dp, top = 80.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            when (card) {
                WrappedCard.INTRO -> IntroCard(wrapped, content)
                WrappedCard.MONEY -> MoneyCard(wrapped, content)
                WrappedCard.SAVED -> SavedCard(wrapped, content)
                WrappedCard.TOP_CATEGORY -> TopCategoryCard(wrapped, content)
                WrappedCard.TOP_SUBCATEGORIES -> TopSubcategoriesCard(wrapped, content)
                WrappedCard.GO_TO_PLACE -> GoToPlaceCard(wrapped, content)
                WrappedCard.BIGGEST_EXPENSE -> BiggestExpenseCard(wrapped, content)
                WrappedCard.NEW_OBSESSION -> NewObsessionCard(wrapped, content)
                WrappedCard.NEW_SUBCATEGORIES -> NewSubcategoriesCard(wrapped, content)
                WrappedCard.RHYTHM -> RhythmCard(wrapped, content)
                WrappedCard.NO_SPEND_STREAK -> StreakCard(wrapped, content)
                WrappedCard.TOP_TAG -> TopTagCard(wrapped, content)
                WrappedCard.WEALTH -> WealthCard(wrapped, content)
                WrappedCard.PERSONA -> PersonaCard(wrapped, content)
                WrappedCard.SUMMARY -> SummaryCard(wrapped)
            }
        }
    }
}

// ── Cards ──────────────────────────────────────────────────────────────────────

@Composable
private fun ColumnScope.IntroCard(wrapped: WrappedDto, color: Color) {
    Overline(stringResource(Res.string.wrapped_intro_overline), color)
    Reveal(150) { BigText(wrapped.year.toString(), color, maxSize = 120) }
    Reveal(500) {
        Body(stringResource(Res.string.wrapped_intro_body, formatCount(wrapped.transactionCount.toLong())), color)
    }
    if (wrapped.partial) Reveal(900) { Caption(stringResource(Res.string.wrapped_intro_partial), color) }
}

@Composable
private fun ColumnScope.MoneyCard(wrapped: WrappedDto, color: Color) {
    Overline(stringResource(Res.string.wrapped_money_overline), color)
    Reveal(150) {
        Column {
            Caption(stringResource(Res.string.wrapped_money_in), color)
            BigText("+" + money(countUp(wrapped.totalIncome.amount())), Mint)
        }
    }
    Spacer(Modifier.height(24.dp))
    Reveal(600) {
        Column {
            Caption(stringResource(Res.string.wrapped_money_out), color)
            BigText(money(countUp(wrapped.totalExpenses.amount())), color)
        }
    }
}

@Composable
private fun ColumnScope.SavedCard(wrapped: WrappedDto, color: Color) {
    val kept = wrapped.totalIncome.amount() - wrapped.totalExpenses.amount()
    val rate = savingsRate(wrapped) ?: 0.0
    Overline(stringResource(Res.string.wrapped_saved_overline), color)
    Reveal(150) { BigText(signedMoney(countUp(kept)), color) }
    Reveal(500) {
        Body(
            if (kept >= 0) stringResource(Res.string.wrapped_saved_body, percent(rate))
            else stringResource(Res.string.wrapped_overspent_body, percent(-rate)),
            color,
        )
    }
    val previous = wrapped.previousYear
    if (previous != null) {
        Reveal(900) {
            Caption(
                stringResource(
                    Res.string.wrapped_saved_previous,
                    wrapped.year - 1,
                    signedMoney(previous.totalIncome.amount() - previous.totalExpenses.amount()),
                ),
                color,
            )
        }
    }
}

@Composable
private fun ColumnScope.TopCategoryCard(wrapped: WrappedDto, color: Color) {
    val top = wrapped.topCategory ?: return
    Overline(stringResource(Res.string.wrapped_top_category_overline), color)
    Reveal(150) { CategoryBadge(top.icon, top.color, size = 96) }
    Spacer(Modifier.height(20.dp))
    Reveal(400) { BigText(top.name, color) }
    Reveal(750) {
        Body(stringResource(Res.string.wrapped_top_category_body, money(top.total.amount()), percent(top.share)), color)
    }
}

@Composable
private fun ColumnScope.TopSubcategoriesCard(wrapped: WrappedDto, color: Color) {
    val subs = wrapped.topSubcategories
    val maxShare = subs.maxOf { it.share }.takeIf { it > 0 } ?: 1.0
    Overline(stringResource(Res.string.wrapped_top_subcategories_overline, subs.size), color)
    Spacer(Modifier.height(8.dp))
    subs.forEachIndexed { i, sub ->
        Reveal(150 + i * 220) { RankedRow(i + 1, sub, (sub.share / maxShare).toFloat(), color) }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun ColumnScope.GoToPlaceCard(wrapped: WrappedDto, color: Color) {
    val place = wrapped.goToPlace ?: return
    Overline(stringResource(Res.string.wrapped_go_to_place_overline), color)
    Reveal(150) { BigText(place.title, color) }
    Reveal(500) {
        BigText(pluralStringResource(Res.plurals.wrapped_visits, place.count, place.count), color.copy(alpha = 0.85f), maxSize = 40)
    }
    Reveal(850) { Body(stringResource(Res.string.wrapped_go_to_place_total, money(place.total.amount())), color) }
}

@Composable
private fun ColumnScope.BiggestExpenseCard(wrapped: WrappedDto, color: Color) {
    val big = wrapped.biggestExpense ?: return
    val locale = LocalAppLocale.current
    Overline(stringResource(Res.string.wrapped_biggest_overline), color)
    Reveal(150) { BigText(money(countUp(big.amount.amount())), color) }
    Reveal(500) { Body(stringResource(Res.string.wrapped_biggest_body, big.title, formatIsoDateLong(big.date, locale)), color) }
    if (big.categoryName != null) {
        Spacer(Modifier.height(16.dp))
        Reveal(850) { CategoryChip(big.icon, big.color, big.categoryName, color) }
    }
}

@Composable
private fun ColumnScope.NewObsessionCard(wrapped: WrappedDto, color: Color) {
    val outlier = wrapped.newObsession ?: return
    Overline(stringResource(Res.string.wrapped_obsession_overline), color)
    Reveal(150) { BigText(outlier.subcategoryName, color) }
    Reveal(500) {
        Body(stringResource(Res.string.wrapped_obsession_body, money(outlier.total.amount()), percent(outlier.deviation)), color)
    }
}

@Composable
private fun ColumnScope.NewSubcategoriesCard(wrapped: WrappedDto, color: Color) {
    Overline(stringResource(Res.string.wrapped_new_overline), color)
    Reveal(150) { Body(stringResource(Res.string.wrapped_new_body), color) }
    Spacer(Modifier.height(20.dp))
    wrapped.newSubcategories.forEachIndexed { i, sub ->
        Reveal(400 + i * 250) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryBadge(sub.icon, sub.color, size = 52)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(sub.name, color = color, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(money(sub.total.amount()), color = color.copy(alpha = 0.75f), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ColumnScope.RhythmCard(wrapped: WrappedDto, color: Color) {
    val weekday = wrapped.busiestWeekday ?: return
    val priciest = wrapped.priciestMonth ?: return
    val locale = LocalAppLocale.current
    Overline(stringResource(Res.string.wrapped_rhythm_overline), color)
    Reveal(150) { BigText(stringResource(weekdayName(weekday.dayOfWeek)).replaceFirstChar { it.uppercase() }, color) }
    Reveal(450) { Body(stringResource(Res.string.wrapped_rhythm_weekday), color) }
    Spacer(Modifier.height(28.dp))
    Reveal(800) {
        StatLine(
            stringResource(Res.string.wrapped_rhythm_priciest),
            platformFormatMonthYear(wrapped.year, priciest.month, locale).replaceFirstChar { it.uppercase() },
            money(priciest.total.amount()),
            color,
        )
    }
    val thriftiest = wrapped.thriftiestMonth
    if (thriftiest != null) {
        Spacer(Modifier.height(14.dp))
        Reveal(1100) {
            StatLine(
                stringResource(Res.string.wrapped_rhythm_thriftiest),
                platformFormatMonthYear(wrapped.year, thriftiest.month, locale).replaceFirstChar { it.uppercase() },
                money(thriftiest.total.amount()),
                color,
            )
        }
    }
}

@Composable
private fun ColumnScope.StreakCard(wrapped: WrappedDto, color: Color) {
    val streak = wrapped.longestNoSpendStreak ?: return
    val locale = LocalAppLocale.current
    val days = countUp(streak.days.toDouble()).roundToLong().toInt()
    Overline(stringResource(Res.string.wrapped_streak_overline), color)
    Reveal(150) { BigText(pluralStringResource(Res.plurals.wrapped_days, days, days), color) }
    Reveal(500) {
        Body(
            stringResource(
                Res.string.wrapped_streak_body,
                formatIsoDateShort(streak.start, locale),
                formatIsoDateShort(streak.end, locale),
            ),
            color,
        )
    }
}

@Composable
private fun ColumnScope.TopTagCard(wrapped: WrappedDto, color: Color) {
    val tag = wrapped.topTag ?: return
    Overline(stringResource(Res.string.wrapped_tag_overline), color)
    Reveal(150) { BigText("#${tag.label}", color) }
    Reveal(500) { Body(pluralStringResource(Res.plurals.wrapped_tag_body, tag.count, tag.count, money(tag.total.amount())), color) }
}

@Composable
private fun ColumnScope.WealthCard(wrapped: WrappedDto, color: Color) {
    val wealth = wrapped.wealth ?: return
    Overline(stringResource(Res.string.wrapped_wealth_overline), color)
    Reveal(150) { BigText(money(countUp(wealth.endBalance.amount())), color) }
    Reveal(500) { Body(stringResource(Res.string.wrapped_wealth_body, money(wealth.startBalance.amount())), color) }
    Spacer(Modifier.height(28.dp))
    Reveal(800) {
        StatLine(stringResource(Res.string.wrapped_wealth_contributions), null, signedMoney(wealth.contributions.amount()), color)
    }
    Spacer(Modifier.height(14.dp))
    Reveal(1100) {
        StatLine(stringResource(Res.string.wrapped_wealth_growth), null, signedMoney(wealth.growth.amount()), color)
    }
}

@Composable
private fun ColumnScope.PersonaCard(wrapped: WrappedDto, color: Color) {
    Overline(stringResource(Res.string.wrapped_persona_overline), color)
    Reveal(300) { BigText(personaTitle(wrapped.persona), color) }
    Reveal(900) { Body(personaBody(wrapped.persona), color) }
}

// ── Building blocks ────────────────────────────────────────────────────────────

@Composable
internal fun Overline(text: String, color: Color) {
    Text(
        text.uppercase(),
        color = color.copy(alpha = 0.8f),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
    )
    Spacer(Modifier.height(16.dp))
}

/** A headline that shrinks to fit rather than wrap past two lines. */
@Composable
internal fun BigText(text: String, color: Color, maxSize: Int = 64) {
    BasicText(
        text = text,
        style = MaterialTheme.typography.displayLarge.copy(
            color = color,
            fontWeight = FontWeight.Black,
            lineHeight = (maxSize * 1.05).sp,
        ),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = maxSize.sp),
    )
}

@Composable
private fun Body(text: String, color: Color) {
    Spacer(Modifier.height(12.dp))
    Text(text, color = color, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun Caption(text: String, color: Color) {
    Spacer(Modifier.height(8.dp))
    Text(text, color = color.copy(alpha = 0.75f), style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun StatLine(label: String, value: String?, amount: String, color: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text(label.uppercase(), color = color.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
            if (value != null) Text(value, color = color, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        Text(amount, color = color, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun RankedRow(rank: Int, sub: WrappedCategoryDto, fraction: Float, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            rank.toString(),
            color = color.copy(alpha = 0.6f),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            modifier = Modifier.width(34.dp),
        )
        CategoryBadge(sub.icon, sub.color, size = 40)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    sub.name,
                    color = color,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(money(sub.total.amount()), color = color, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(6.dp))
            val grow = remember { Animatable(0f) }
            LaunchedEffect(Unit) { grow.animateTo(fraction, tween(900, easing = FastOutSlowInEasing)) }
            ShareBar(fraction = grow.value, color = color, height = 8.dp)
        }
    }
}

/** A category's icon on a white disc, tinted with the category's colour. */
@Composable
internal fun CategoryBadge(icon: String?, color: String?, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size * 0.3).dp))
            .background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Icon(iconByName(icon), contentDescription = null, tint = colorHexByName(color), modifier = Modifier.size((size * 0.55).dp))
    }
}

@Composable
private fun CategoryChip(icon: String?, color: String?, name: String, textColor: Color) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.18f))
            .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryBadge(icon, color, size = 28)
        Spacer(Modifier.width(8.dp))
        Text(name, color = textColor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

/** Fades and slides [content] in, [delayMillis] after the card appears. */
@Composable
private fun Reveal(delayMillis: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        visible = true
    }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(500))
    val offset by animateDpAsState(if (visible) 0.dp else 28.dp, tween(600, easing = FastOutSlowInEasing))
    Box(Modifier.graphicsLayer { this.alpha = alpha; translationY = offset.toPx() }) { content() }
}

/** [target], counted up from zero when the card appears. */
@Composable
private fun countUp(target: Double, durationMillis: Int = 1400): Double {
    val fraction = remember { Animatable(0f) }
    LaunchedEffect(target) { fraction.animateTo(1f, tween(durationMillis, delayMillis = 200, easing = FastOutSlowInEasing)) }
    return target * fraction.value
}

// ── Formatting ─────────────────────────────────────────────────────────────────

internal fun String.amount(): Double = toDoubleOrNull() ?: 0.0

internal fun money(value: Double): String = "${formatRoundedAmount(value)} €"

internal fun signedMoney(value: Double): String =
    (if (value > 0.5) "+" else if (value < -0.5) "−" else "") + money(abs(value))

/** A fraction as a whole percentage, without the sign: 0.253 → "25". */
internal fun percent(fraction: Double): String = platformFormatInteger(abs(fraction * 100).roundToLong(), "")

internal fun formatCount(count: Long): String = platformFormatInteger(count, "")

private fun weekdayName(dayOfWeek: Int): StringResource = when (dayOfWeek) {
    1 -> Res.string.weekday_1
    2 -> Res.string.weekday_2
    3 -> Res.string.weekday_3
    4 -> Res.string.weekday_4
    5 -> Res.string.weekday_5
    6 -> Res.string.weekday_6
    else -> Res.string.weekday_7
}

@Composable
internal fun personaTitle(persona: WrappedPersonaDto): String = when (persona.key) {
    "SAVER" -> stringResource(Res.string.persona_saver)
    "CATEGORY_LOVER" -> stringResource(Res.string.persona_category_lover, persona.param.orEmpty())
    "MINIMALIST" -> stringResource(Res.string.persona_minimalist)
    "REGULAR" -> stringResource(Res.string.persona_regular, persona.param.orEmpty())
    else -> stringResource(Res.string.persona_balanced)
}

@Composable
private fun personaBody(persona: WrappedPersonaDto): String = when (persona.key) {
    "SAVER" -> stringResource(Res.string.persona_saver_body)
    "CATEGORY_LOVER" -> stringResource(Res.string.persona_category_lover_body)
    "MINIMALIST" -> stringResource(Res.string.persona_minimalist_body)
    "REGULAR" -> stringResource(Res.string.persona_regular_body)
    else -> stringResource(Res.string.persona_balanced_body)
}
