package com.xavierclavel.bankable.wrapped

import com.xavierclavel.bankable.model.WrappedCategoryDto
import com.xavierclavel.bankable.model.WrappedDto
import com.xavierclavel.bankable.model.WrappedPersonaDto
import com.xavierclavel.bankable.model.WrappedStreakDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WrappedCardsTest {
    private val bare = WrappedDto(
        year = 2026,
        partial = true,
        transactionCount = 40,
        totalIncome = "0",
        totalExpenses = "800.00",
        persona = WrappedPersonaDto("BALANCED"),
    )

    private fun category(name: String) = WrappedCategoryDto(1, name, "green", "cart", "100.00", 0.5)

    @Test
    fun alwaysPlaysTheFixedCards() {
        assertEquals(
            listOf(WrappedCard.INTRO, WrappedCard.MONEY, WrappedCard.PERSONA, WrappedCard.SUMMARY),
            wrappedCards(bare),
        )
    }

    @Test
    fun addsACardForEachStatPresent() {
        val cards = wrappedCards(
            bare.copy(
                totalIncome = "1000.00",
                topCategory = category("Food"),
                topSubcategories = listOf(category("Groceries"), category("Restaurants")),
                longestNoSpendStreak = WrappedStreakDto(12, "2026-03-01", "2026-03-12"),
            ),
        )
        assertEquals(
            listOf(
                WrappedCard.INTRO,
                WrappedCard.MONEY,
                WrappedCard.SAVED,
                WrappedCard.TOP_CATEGORY,
                WrappedCard.TOP_SUBCATEGORIES,
                WrappedCard.NO_SPEND_STREAK,
                WrappedCard.PERSONA,
                WrappedCard.SUMMARY,
            ),
            cards,
        )
    }

    @Test
    fun skipsThinStats() {
        val cards = wrappedCards(
            bare.copy(
                topSubcategories = listOf(category("Groceries")),
                longestNoSpendStreak = WrappedStreakDto(2, "2026-03-01", "2026-03-02"),
            ),
        )
        assertEquals(4, cards.size)
    }

    @Test
    fun computesTheSavingsRate() {
        assertEquals(0.2, savingsRate(bare.copy(totalIncome = "1000.00")))
        assertNull(savingsRate(bare))
    }
}
