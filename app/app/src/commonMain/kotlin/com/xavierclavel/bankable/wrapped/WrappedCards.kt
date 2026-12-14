package com.xavierclavel.bankable.wrapped

import com.xavierclavel.bankable.model.WrappedDto

/** The story's cards, in the order they play. */
enum class WrappedCard {
    INTRO,
    MONEY,
    SAVED,
    TOP_CATEGORY,
    TOP_SUBCATEGORIES,
    GO_TO_PLACE,
    BIGGEST_EXPENSE,
    NEW_OBSESSION,
    NEW_SUBCATEGORIES,
    RHYTHM,
    NO_SPEND_STREAK,
    TOP_TAG,
    WEALTH,
    PERSONA,
    SUMMARY,
}

// A gap of a day or two between expenses isn't worth a card.
private const val MIN_STREAK_DAYS = 3

/** The cards [wrapped] has data for. Intro, money, persona and summary always play. */
fun wrappedCards(wrapped: WrappedDto): List<WrappedCard> = buildList {
    add(WrappedCard.INTRO)
    add(WrappedCard.MONEY)
    if ((wrapped.totalIncome.toDoubleOrNull() ?: 0.0) > 0.0) add(WrappedCard.SAVED)
    if (wrapped.topCategory != null) add(WrappedCard.TOP_CATEGORY)
    if (wrapped.topSubcategories.size >= 2) add(WrappedCard.TOP_SUBCATEGORIES)
    if (wrapped.goToPlace != null) add(WrappedCard.GO_TO_PLACE)
    if (wrapped.biggestExpense != null) add(WrappedCard.BIGGEST_EXPENSE)
    if (wrapped.newObsession != null) add(WrappedCard.NEW_OBSESSION)
    if (wrapped.newSubcategories.isNotEmpty()) add(WrappedCard.NEW_SUBCATEGORIES)
    if (wrapped.busiestWeekday != null && wrapped.priciestMonth != null) add(WrappedCard.RHYTHM)
    if ((wrapped.longestNoSpendStreak?.days ?: 0) >= MIN_STREAK_DAYS) add(WrappedCard.NO_SPEND_STREAK)
    if (wrapped.topTag != null) add(WrappedCard.TOP_TAG)
    if (wrapped.wealth != null) add(WrappedCard.WEALTH)
    add(WrappedCard.PERSONA)
    add(WrappedCard.SUMMARY)
}

/** Fraction of income kept over the year, or null without income. */
fun savingsRate(wrapped: WrappedDto): Double? {
    val income = wrapped.totalIncome.toDoubleOrNull() ?: return null
    val expenses = wrapped.totalExpenses.toDoubleOrNull() ?: return null
    return if (income > 0.0) (income - expenses) / income else null
}
