package com.xavierclavel.controllers

import com.xavierclavel.ApplicationTest
import com.xavierclavel.TestBuilderWrapper
import com.xavierclavel.dtos.CategoryIn
import com.xavierclavel.dtos.ExpenseIn
import com.xavierclavel.dtos.TagIn
import com.xavierclavel.dtos.investment.AccountReportIn
import com.xavierclavel.dtos.investment.InvestmentAccountIn
import com.xavierclavel.dtos.wrapped.PersonaKey
import com.xavierclavel.dtos.wrapped.WrappedCategory
import com.xavierclavel.dtos.wrapped.WrappedPlace
import com.xavierclavel.dtos.wrapped.WrappedStreak
import com.xavierclavel.enums.ExpenseType
import com.xavierclavel.services.WrappedService
import com.xavierclavel.services.longestGap
import com.xavierclavel.services.persona
import com.xavierclavel.utils.assertWrappedNotFound
import com.xavierclavel.utils.createAccount
import com.xavierclavel.utils.createAccountReport
import com.xavierclavel.utils.createCategory
import com.xavierclavel.utils.createExpense
import com.xavierclavel.utils.createTag
import com.xavierclavel.utils.getWrapped
import com.xavierclavel.utils.getWrappedYears
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.koin.test.inject
import java.math.BigDecimal
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WrappedControllerTest: ApplicationTest() {
    private val wrappedService by inject<WrappedService>()

    private val expense = ExpenseIn(
        title = "Carrefour",
        amount = BigDecimal("20.00"),
        currency = "eur",
        date = LocalDate.parse("2025-01-01"),
        categoryId = null,
        type = ExpenseType.EXPENSE,
    )
    private val categoryIn = CategoryIn(name = "Groceries", type = ExpenseType.EXPENSE, color = "#00ff00", icon = "cart")

    private fun today(date: String) {
        wrappedService.clock = Clock.fixed(LocalDate.parse(date).atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    }

    @AfterEach
    fun resetClock() {
        wrappedService.clock = Clock.systemDefaultZone()
    }

    /**
     * 2024: one grocery run. 2025: 28 Carrefour runs every other day from January 1 to
     * February 24, a 500 € flight on June 10 (tagged), a salary, and a future-dated expense.
     */
    private suspend fun TestBuilderWrapper.seedYear() {
        val groceries = client.createCategory(categoryIn).subcategories[0].id
        val travel = client.createCategory(categoryIn.copy(name = "Travel", color = "#0000ff", icon = "plane")).subcategories[0].id
        val salary = client.createCategory(categoryIn.copy(name = "Salary", type = ExpenseType.INCOME)).subcategories[0].id
        val work = client.createTag(TagIn("Work")).id

        client.createExpense(expense.copy(categoryId = groceries, amount = BigDecimal("10.00"), date = LocalDate.parse("2024-03-01")))
        repeat(28) { i ->
            client.createExpense(expense.copy(
                title = if (i % 4 == 1) " carrefour " else "Carrefour",
                categoryId = groceries,
                date = LocalDate.parse("2025-01-01").plusDays(2L * i),
            ))
        }
        client.createExpense(expense.copy(title = "Flight", categoryId = travel, amount = BigDecimal("500.00"), date = LocalDate.parse("2025-06-10"), tagIds = listOf(work)))
        client.createExpense(expense.copy(title = "Salary", categoryId = salary, amount = BigDecimal("3000.00"), date = LocalDate.parse("2025-01-31"), type = ExpenseType.INCOME))
        client.createExpense(expense.copy(title = "Future", categoryId = travel, amount = BigDecimal("9999.00"), date = LocalDate.parse("2025-12-20")))
    }

    @Test
    fun `build the year in review`() = runTestAsUser {
        today("2025-12-15")
        seedYear()

        val wrapped = client.getWrapped(2025)

        assertEquals(2025, wrapped.year)
        assertTrue(wrapped.partial)
        assertEquals(30, wrapped.transactionCount)
        assertEquals(BigDecimal("1060.00"), wrapped.totalExpenses)
        assertEquals(BigDecimal("3000.00"), wrapped.totalIncome)
        assertEquals(BigDecimal("10.00"), wrapped.previousYear?.totalExpenses)

        assertEquals("Groceries", wrapped.topCategory?.name)
        assertEquals("#00ff00", wrapped.topCategory?.color)
        assertEquals(BigDecimal("560.00"), wrapped.topCategory?.total)
        assertEquals(0.5283, wrapped.topCategory?.share)
        assertEquals(2, wrapped.topSubcategories.size)

        assertEquals(28, wrapped.goToPlace?.count)
        assertEquals("Carrefour", wrapped.goToPlace?.title)
        assertEquals("Flight", wrapped.biggestExpense?.title)
        assertEquals("plane", wrapped.biggestExpense?.icon)

        assertEquals(listOf("Travel"), wrapped.newSubcategories.map { it.name })
        // Travel is new this year: it gets its own card, so the obsession is the next outlier.
        assertEquals("Groceries", wrapped.newObsession?.subcategoryName)
        assertEquals(2, wrapped.busiestWeekday?.dayOfWeek)
        assertEquals(6, wrapped.priciestMonth?.month)
        assertEquals(2, wrapped.thriftiestMonth?.month)
        assertEquals(WrappedStreak(105, LocalDate.parse("2025-02-25"), LocalDate.parse("2025-06-09")), wrapped.longestNoSpendStreak)
        assertEquals("Work", wrapped.topTag?.label)
        assertNull(wrapped.wealth)
        assertEquals(PersonaKey.SAVER, wrapped.persona.key)

        assertEquals(listOf(2025), client.getWrappedYears())
    }

    @Test
    fun `include how the accounts moved`() = runTestAsUser {
        today("2025-12-15")
        seedYear()
        val account = client.createAccount(InvestmentAccountIn(name = "PEA"))
        client.createAccountReport(account.id, AccountReportIn(BigDecimal("1000.00"), LocalDate.parse("2024-12-31")))
        client.createAccountReport(account.id, AccountReportIn(BigDecimal("1500.00"), LocalDate.parse("2025-12-01")))

        val wealth = client.getWrapped(2025).wealth

        assertEquals(0, BigDecimal("1000").compareTo(wealth?.startBalance))
        assertEquals(0, BigDecimal("1500").compareTo(wealth?.endBalance))
    }

    @Test
    fun `only open during the season`() = runTestAsUser {
        seedYear()

        today("2025-11-30")
        client.assertWrappedNotFound(2025)
        assertEquals(emptyList(), client.getWrappedYears())

        today("2026-01-31")
        assertEquals(listOf(2025), client.getWrappedYears())
        client.assertWrappedNotFound(2024)
        assertTrue(!client.getWrapped(2025).partial)

        today("2026-02-01")
        client.assertWrappedNotFound(2025)
    }

    @Test
    fun `need enough entries`() = runTestAsUser {
        today("2025-12-15")
        repeat(29) { client.createExpense(expense) }
        client.assertWrappedNotFound(2025)
        assertEquals(emptyList(), client.getWrappedYears())
    }

    @Test
    fun `leave uncategorized expenses out of rankings and the first year without news`() = runTestAsUser {
        today("2025-12-15")
        repeat(30) { client.createExpense(expense) }

        val wrapped = client.getWrapped(2025)

        assertEquals(BigDecimal("600.00"), wrapped.totalExpenses)
        assertNull(wrapped.topCategory)
        assertEquals(emptyList(), wrapped.topSubcategories)
        assertEquals(emptyList(), wrapped.newSubcategories)
        assertNull(wrapped.previousYear)
        assertNull(wrapped.biggestExpense?.categoryName)
        assertNull(wrapped.thriftiestMonth)
        assertNull(wrapped.longestNoSpendStreak)
        assertEquals(30, wrapped.goToPlace?.count)
    }

    @Test
    fun `not see another user's data`() = runTest {
        runAsUser1 {
            today("2025-12-15")
            seedYear()
        }
        runAsUser2 {
            client.assertWrappedNotFound(2025)
        }
    }

    @Test
    fun `find the longest gap between expense days`() {
        val days = listOf("2025-01-30", "2025-01-31", "2025-02-03", "2025-02-05").map(LocalDate::parse)
        assertEquals(WrappedStreak(2, LocalDate.parse("2025-02-01"), LocalDate.parse("2025-02-02")), longestGap(days))
        assertNull(longestGap(days.take(2)))
        assertNull(longestGap(emptyList()))
    }

    @Test
    fun `pick the first persona that matches`() {
        val category = WrappedCategory(1, "Food", "", "", BigDecimal(400), 0.4)
        val place = WrappedPlace("Bakery", 120, BigDecimal(300))
        val streak = WrappedStreak(20, LocalDate.parse("2025-01-01"), LocalDate.parse("2025-01-20"))

        assertEquals(PersonaKey.SAVER, persona(BigDecimal(1000), BigDecimal(700), category, streak, place).key)
        val lover = persona(BigDecimal(1000), BigDecimal(900), category, streak, place)
        assertEquals(PersonaKey.CATEGORY_LOVER, lover.key)
        assertEquals("Food", lover.param)
        assertEquals(PersonaKey.MINIMALIST, persona(BigDecimal.ZERO, BigDecimal(900), null, streak, place).key)
        assertEquals(PersonaKey.REGULAR, persona(BigDecimal.ZERO, BigDecimal(900), null, null, place).key)
        assertEquals(PersonaKey.BALANCED, persona(BigDecimal.ZERO, BigDecimal(900), null, null, null).key)
    }
}
