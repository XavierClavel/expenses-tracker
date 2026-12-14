package com.xavierclavel.bankable.wrapped

import com.xavierclavel.bankable.resources.Res
import com.xavierclavel.bankable.resources.wrapped_share
import com.xavierclavel.bankable.resources.wrapped_share_chooser
import com.xavierclavel.bankable.resources.wrapped_show_amounts
import com.xavierclavel.bankable.resources.wrapped_summary_entries
import com.xavierclavel.bankable.resources.wrapped_summary_go_to_place
import com.xavierclavel.bankable.resources.wrapped_summary_kept
import com.xavierclavel.bankable.resources.wrapped_summary_savings_rate
import com.xavierclavel.bankable.resources.wrapped_summary_spent
import com.xavierclavel.bankable.resources.wrapped_summary_title
import com.xavierclavel.bankable.resources.wrapped_summary_top_category
import com.xavierclavel.bankable.resources.wrapped_visits
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xavierclavel.bankable.model.WrappedDto
import com.xavierclavel.bankable.platform.shareImage
import com.xavierclavel.bankable.ui.PrimaryButton
import com.xavierclavel.bankable.ui.theme.Mint
import com.xavierclavel.bankable.ui.theme.OnMint
import com.xavierclavel.bankable.ui.theme.WrappedDeep
import com.xavierclavel.bankable.ui.theme.WrappedPink
import com.xavierclavel.bankable.ui.theme.WrappedViolet
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The closing card: the year's headlines on one card, shareable as an image. Amounts are
 * hidden by default, so sharing shows rates and rankings rather than what you earn.
 */
@Composable
internal fun ColumnScope.SummaryCard(wrapped: WrappedDto) {
    var showAmounts by remember { mutableStateOf(false) }
    val layer = rememberGraphicsLayer()
    val scope = rememberCoroutineScope()
    val chooserTitle = stringResource(Res.string.wrapped_share_chooser)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawWithContent {
                layer.record { this@drawWithContent.drawContent() }
                drawLayer(layer)
            }
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(WrappedPink, WrappedViolet, WrappedDeep)))
            .padding(24.dp),
    ) {
        Text(
            stringResource(Res.string.wrapped_summary_title, wrapped.year).uppercase(),
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            personaTitle(wrapped.persona),
            color = Color.White,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
        )
        Spacer(Modifier.height(20.dp))

        val rate = savingsRate(wrapped)
        if (showAmounts) {
            SummaryRow(stringResource(Res.string.wrapped_summary_spent), money(wrapped.totalExpenses.amount()))
            SummaryRow(
                stringResource(Res.string.wrapped_summary_kept),
                signedMoney(wrapped.totalIncome.amount() - wrapped.totalExpenses.amount()),
            )
        } else {
            SummaryRow(stringResource(Res.string.wrapped_summary_entries), formatCount(wrapped.transactionCount.toLong()))
            if (rate != null) {
                SummaryRow(stringResource(Res.string.wrapped_summary_savings_rate), (if (rate < 0) "−" else "") + percent(rate) + " %")
            }
        }
        wrapped.topCategory?.let { top ->
            SummaryRow(
                stringResource(Res.string.wrapped_summary_top_category),
                top.name,
                trailing = if (showAmounts) money(top.total.amount()) else percent(top.share) + " %",
                icon = top.icon,
                iconColor = top.color,
            )
        }
        wrapped.goToPlace?.let { place ->
            SummaryRow(
                stringResource(Res.string.wrapped_summary_go_to_place),
                place.title,
                trailing = if (showAmounts) money(place.total.amount())
                else pluralStringResource(Res.plurals.wrapped_visits, place.count, place.count),
            )
        }
        Spacer(Modifier.height(12.dp))
        Text("Bankable", color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }

    Spacer(Modifier.height(20.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(Res.string.wrapped_show_amounts),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = showAmounts,
            onCheckedChange = { showAmounts = it },
            colors = SwitchDefaults.colors(checkedTrackColor = Mint, checkedThumbColor = OnMint),
        )
    }
    Spacer(Modifier.height(16.dp))
    PrimaryButton(
        text = stringResource(Res.string.wrapped_share),
        icon = Icons.Outlined.Share,
        onClick = {
            scope.launch {
                shareImage(layer.toImageBitmap(), "bankable-wrapped-${wrapped.year}.png", chooserTitle)
            }
        },
    )
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    trailing: String? = null,
    icon: String? = null,
    iconColor: String? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (icon != null) {
            CategoryBadge(icon, iconColor, size = 34)
            Spacer(Modifier.width(10.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(label.uppercase(), color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp)
            Text(
                value,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailing != null) {
            Text(trailing, color = SummaryAccent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

// A pale orange that stays readable over the pink-to-violet gradient.
private val SummaryAccent = Color(0xFFFFD2B0)
