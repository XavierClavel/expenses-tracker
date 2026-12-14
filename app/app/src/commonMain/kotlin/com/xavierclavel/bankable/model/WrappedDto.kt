package com.xavierclavel.bankable.model

import kotlinx.serialization.Serializable

// A year in review, from GET /wrapped/{year}. Amounts arrive as decimal strings, like
// the rest of the API. Every nullable field backs one story card, skipped when null.
@Serializable
data class WrappedDto(
    val year: Int,
    val partial: Boolean,
    val transactionCount: Int,
    val totalIncome: String,
    val totalExpenses: String,
    val previousYear: WrappedYearTotalsDto? = null,
    val topCategory: WrappedCategoryDto? = null,
    val topSubcategories: List<WrappedCategoryDto> = emptyList(),
    val goToPlace: WrappedPlaceDto? = null,
    val biggestExpense: WrappedExpenseDto? = null,
    val newObsession: SubcategoryOutlierDto? = null,
    val newSubcategories: List<WrappedCategoryDto> = emptyList(),
    val busiestWeekday: WrappedWeekdayDto? = null,
    val priciestMonth: WrappedMonthDto? = null,
    val thriftiestMonth: WrappedMonthDto? = null,
    val longestNoSpendStreak: WrappedStreakDto? = null,
    val topTag: WrappedTagDto? = null,
    val wealth: WrappedWealthDto? = null,
    val persona: WrappedPersonaDto,
)

@Serializable
data class WrappedYearTotalsDto(val totalIncome: String, val totalExpenses: String)

// [color] is a color name from constants/AppColors, [icon] an icon name from AppIcons.
// [share] is the fraction of the year's expenses (0.25 = 25 %).
@Serializable
data class WrappedCategoryDto(
    val id: Int,
    val name: String,
    val color: String,
    val icon: String,
    val total: String,
    val share: Double,
)

@Serializable
data class WrappedPlaceDto(val title: String, val count: Int, val total: String)

@Serializable
data class WrappedExpenseDto(
    val title: String,
    val amount: String,
    val date: String,
    val categoryName: String? = null,
    val color: String? = null,
    val icon: String? = null,
)

// [dayOfWeek] is ISO: 1 = Monday … 7 = Sunday.
@Serializable
data class WrappedWeekdayDto(val dayOfWeek: Int, val total: String)

@Serializable
data class WrappedMonthDto(val month: Int, val total: String)

@Serializable
data class WrappedStreakDto(val days: Int, val start: String, val end: String)

@Serializable
data class WrappedTagDto(val label: String, val total: String, val count: Int)

@Serializable
data class WrappedWealthDto(
    val startBalance: String,
    val endBalance: String,
    val contributions: String,
    val growth: String,
)

// [key] is one of SAVER, CATEGORY_LOVER, MINIMALIST, REGULAR, BALANCED. Kept a String so
// a persona added on the backend later falls back to BALANCED instead of failing to parse.
@Serializable
data class WrappedPersonaDto(val key: String, val param: String? = null)
