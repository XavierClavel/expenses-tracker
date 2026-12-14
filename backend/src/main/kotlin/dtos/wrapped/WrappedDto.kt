package com.xavierclavel.dtos.wrapped

import com.xavierclavel.dtos.summary.SubcategoryOutlier
import com.xavierclavel.utils.BigDecimalSerializer
import com.xavierclavel.utils.LocalDateSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.LocalDate

/**
 * A user's year in review. Every nullable field backs one story card, which the app skips
 * when the field is null (not enough data for it).
 *
 * Every ranking, streak and "biggest" stat looks at expenses only, never income.
 *
 * @property partial The year is still in progress: stats run up to today.
 * @property transactionCount Expenses and incomes logged over the year.
 */
@Serializable
data class WrappedDto(
    val year: Int,
    val partial: Boolean,
    val transactionCount: Int,
    @Serializable(with = BigDecimalSerializer::class)
    val totalIncome: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val totalExpenses: BigDecimal,
    val previousYear: WrappedYearTotals?,
    val topCategory: WrappedCategory?,
    val topSubcategories: List<WrappedCategory>,
    val goToPlace: WrappedPlace?,
    val biggestExpense: WrappedExpense?,
    val newObsession: SubcategoryOutlier?,
    val newSubcategories: List<WrappedCategory>,
    val busiestWeekday: WrappedWeekday?,
    val priciestMonth: WrappedMonth?,
    val thriftiestMonth: WrappedMonth?,
    val longestNoSpendStreak: WrappedStreak?,
    val topTag: WrappedTag?,
    val wealth: WrappedWealth?,
    val persona: WrappedPersona,
)

@Serializable
data class WrappedYearTotals(
    @Serializable(with = BigDecimalSerializer::class)
    val totalIncome: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val totalExpenses: BigDecimal,
)

/**
 * A category or subcategory ranked by what was spent on it.
 *
 * @property share Fraction of the year's expenses it took (0.25 = 25 %).
 */
@Serializable
data class WrappedCategory(
    val id: Long,
    val name: String,
    val color: String,
    val icon: String,
    @Serializable(with = BigDecimalSerializer::class)
    val total: BigDecimal,
    val share: Double,
)

/** The expense title logged most often. */
@Serializable
data class WrappedPlace(
    val title: String,
    val count: Int,
    @Serializable(with = BigDecimalSerializer::class)
    val total: BigDecimal,
)

@Serializable
data class WrappedExpense(
    val title: String,
    @Serializable(with = BigDecimalSerializer::class)
    val amount: BigDecimal,
    @Serializable(with = LocalDateSerializer::class)
    val date: LocalDate,
    val categoryName: String?,
    val color: String?,
    val icon: String?,
)

/** @property dayOfWeek ISO day of week, 1 (Monday) to 7 (Sunday). */
@Serializable
data class WrappedWeekday(
    val dayOfWeek: Int,
    @Serializable(with = BigDecimalSerializer::class)
    val total: BigDecimal,
)

@Serializable
data class WrappedMonth(
    val month: Int,
    @Serializable(with = BigDecimalSerializer::class)
    val total: BigDecimal,
)

/** The longest run of days without an expense, between two days that had one. */
@Serializable
data class WrappedStreak(
    val days: Int,
    @Serializable(with = LocalDateSerializer::class)
    val start: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val end: LocalDate,
)

@Serializable
data class WrappedTag(
    val label: String,
    @Serializable(with = BigDecimalSerializer::class)
    val total: BigDecimal,
    val count: Int,
)

/**
 * How the user's accounts moved over the year.
 *
 * @property contributions Net money put into the accounts over the year.
 * @property growth What the accounts gained on their own: the change in balance that
 *   contributions don't explain.
 */
@Serializable
data class WrappedWealth(
    @Serializable(with = BigDecimalSerializer::class)
    val startBalance: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val endBalance: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val contributions: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class)
    val growth: BigDecimal,
)

/**
 * A label summing up the year. The app turns [key] into localized text; [param] fills it
 * in where the label needs one (the category name for [PersonaKey.CATEGORY_LOVER]).
 */
@Serializable
data class WrappedPersona(
    val key: PersonaKey,
    val param: String? = null,
)

@Serializable
enum class PersonaKey {
    SAVER,
    CATEGORY_LOVER,
    MINIMALIST,
    REGULAR,
    BALANCED,
}
