package com.xavierclavel.services

import com.xavierclavel.dtos.wrapped.PersonaKey
import com.xavierclavel.dtos.wrapped.WrappedCategory
import com.xavierclavel.dtos.wrapped.WrappedDto
import com.xavierclavel.dtos.wrapped.WrappedExpense
import com.xavierclavel.dtos.wrapped.WrappedMonth
import com.xavierclavel.dtos.wrapped.WrappedPersona
import com.xavierclavel.dtos.wrapped.WrappedPlace
import com.xavierclavel.dtos.wrapped.WrappedStreak
import com.xavierclavel.dtos.wrapped.WrappedTag
import com.xavierclavel.dtos.wrapped.WrappedWealth
import com.xavierclavel.dtos.wrapped.WrappedWeekday
import com.xavierclavel.dtos.wrapped.WrappedYearTotals
import com.xavierclavel.enums.ExpenseType
import com.xavierclavel.exceptions.NotFoundCause
import com.xavierclavel.exceptions.NotFoundException
import io.ebean.DB
import io.ebean.SqlQuery
import io.ebean.SqlRow
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Clock
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// A year needs at least this many entries to get a Wrapped.
const val WRAPPED_MIN_TRANSACTIONS = 30

// The new obsession is the expense outlier picked with the summary screen's defaults.
private const val OBSESSION_THRESHOLD = 0.5
private val OBSESSION_MIN_TOTAL = BigDecimal(250)
private const val OBSESSION_YEARS_AROUND = 2

// Persona thresholds, checked in this order.
private val SAVER_MIN_RATE = BigDecimal("0.30")
private const val CATEGORY_LOVER_MIN_SHARE = 0.35
private const val MINIMALIST_MIN_STREAK = 14
private const val REGULAR_MIN_VISITS = 100

private const val TOP_SUBCATEGORIES = 5
private const val NEW_SUBCATEGORIES = 3

/**
 * Builds each user's year in review. A Wrapped is only open during its season, from
 * December 1 of its year to January 31 of the next, like Spotify's.
 */
class WrappedService: KoinComponent {
    private val summaryService: SummaryService by inject()
    private val accountService: AccountService by inject()

    /** Overridden by tests to move "today" into or out of the season. */
    var clock: Clock = Clock.systemDefaultZone()

    private fun today(): LocalDate = LocalDate.now(clock)

    /** The year whose season contains [today], if any. */
    fun yearInSeason(today: LocalDate = today()): Int? = when (today.monthValue) {
        12 -> today.year
        1 -> today.year - 1
        else -> null
    }

    /** The years the user can open a Wrapped for right now: at most one. */
    fun availableYears(userId: Long): List<Int> {
        val year = yearInSeason() ?: return emptyList()
        val window = window(year)
        return if (totals(userId, window.first, window.second).count >= WRAPPED_MIN_TRANSACTIONS) listOf(year) else emptyList()
    }

    fun wrappedOfYear(userId: Long, year: Int): WrappedDto {
        if (yearInSeason() != year) throw NotFoundException(NotFoundCause.WRAPPED_NOT_FOUND)
        val (start, end) = window(year)
        val totals = totals(userId, start, end)
        if (totals.count < WRAPPED_MIN_TRANSACTIONS) throw NotFoundException(NotFoundCause.WRAPPED_NOT_FOUND)

        val previous = totals(userId, start.minusYears(1), start)
            .takeIf { it.count > 0 }
            ?.let { WrappedYearTotals(totalIncome = it.income, totalExpenses = it.expenses) }
        val topCategory = topCategories(userId, start, end, totals.expenses)
        val goToPlace = goToPlace(userId, start, end)
        val months = monthTotals(userId, start, end)
        val streak = longestNoSpendStreak(userId, start, end)
        val newSubcategories = newSubcategories(userId, start, end, totals.expenses)
        val newIds = newSubcategories.map { it.id }.toSet()

        return WrappedDto(
            year = year,
            partial = end < LocalDate.of(year + 1, 1, 1),
            transactionCount = totals.count,
            totalIncome = totals.income,
            totalExpenses = totals.expenses,
            previousYear = previous,
            topCategory = topCategory,
            topSubcategories = topSubcategories(userId, start, end, totals.expenses),
            goToPlace = goToPlace,
            biggestExpense = biggestExpense(userId, start, end),
            // A subcategory new this year always runs above its mean: it has its own card.
            newObsession = summaryService
                .outliersOfYear(userId, year, OBSESSION_THRESHOLD, OBSESSION_MIN_TOTAL, OBSESSION_YEARS_AROUND)
                .firstOrNull { it.type == ExpenseType.EXPENSE && it.subcategoryId !in newIds },
            newSubcategories = newSubcategories.take(NEW_SUBCATEGORIES),
            busiestWeekday = busiestWeekday(userId, start, end),
            priciestMonth = months.maxWithOrNull(compareBy<WrappedMonth> { it.total }.thenBy { -it.month }),
            thriftiestMonth = months.takeIf { it.size >= 2 }?.minWithOrNull(compareBy<WrappedMonth> { it.total }.thenBy { it.month }),
            longestNoSpendStreak = streak,
            topTag = topTag(userId, start, end),
            wealth = wealth(userId, year),
            persona = persona(totals.income, totals.expenses, topCategory, streak, goToPlace),
        )
    }

    /** The year's dates, from January 1 up to today at the latest (end excluded). */
    private fun window(year: Int): Pair<LocalDate, LocalDate> {
        val start = LocalDate.of(year, 1, 1)
        // Future-dated entries (recurring expenses create them ahead) haven't happened yet.
        val end = minOf(start.plusYears(1), today().plusDays(1))
        return start to end
    }

    private data class Totals(val count: Int, val income: BigDecimal, val expenses: BigDecimal)

    private fun totals(userId: Long, start: LocalDate, end: LocalDate): Totals {
        val row = query(
            """
            select
              count(*) as cnt,
              coalesce(sum(amount) filter (where type = 'INCOME'), 0) as income,
              coalesce(sum(amount) filter (where type = 'EXPENSE'), 0) as expenses
            from expenses
            where user_id = :userId and date >= :start and date < :end
            """,
            userId, start, end,
        ).findOne()!!
        return Totals(row.getLong("cnt").toInt(), row.getBigDecimal("income"), row.getBigDecimal("expenses"))
    }

    private fun topCategories(userId: Long, start: LocalDate, end: LocalDate, totalExpenses: BigDecimal): WrappedCategory? =
        query(
            """
            select c.id as id, c.name as name, c.color as color, c.icon as icon, sum(e.amount) as total
            from expenses e
            join subcategories s on s.id = e.category_id
            join categories c on c.id = s.parent_category_id
            where e.user_id = :userId and e.date >= :start and e.date < :end and e.type = 'EXPENSE'
            group by c.id, c.name, c.color, c.icon
            order by total desc, c.name
            limit 1
            """,
            userId, start, end,
        ).findList().map { it.toCategory(totalExpenses) }.firstOrNull()

    private fun topSubcategories(userId: Long, start: LocalDate, end: LocalDate, totalExpenses: BigDecimal): List<WrappedCategory> =
        query(
            """
            select s.id as id, s.name as name, c.color as color,
              case when s.is_default then c.icon else s.icon end as icon,
              sum(e.amount) as total
            from expenses e
            join subcategories s on s.id = e.category_id
            join categories c on c.id = s.parent_category_id
            where e.user_id = :userId and e.date >= :start and e.date < :end and e.type = 'EXPENSE'
            group by s.id, s.name, c.color, s.is_default, s.icon, c.icon
            order by total desc, s.name
            limit $TOP_SUBCATEGORIES
            """,
            userId, start, end,
        ).findList().map { it.toCategory(totalExpenses) }

    /**
     * The subcategories first spent on this year, biggest first. Empty in the user's
     * first year, where everything would be new.
     */
    private fun newSubcategories(userId: Long, start: LocalDate, end: LocalDate, totalExpenses: BigDecimal): List<WrappedCategory> {
        val hasHistory = query(
            "select count(*) as cnt from expenses where user_id = :userId and date < :start",
            userId, start, end,
        ).findOne()!!.getLong("cnt") > 0
        if (!hasHistory) return emptyList()
        return query(
            """
            select s.id as id, s.name as name, c.color as color,
              case when s.is_default then c.icon else s.icon end as icon,
              sum(e.amount) as total
            from expenses e
            join subcategories s on s.id = e.category_id
            join categories c on c.id = s.parent_category_id
            where e.user_id = :userId and e.date < :end and e.type = 'EXPENSE'
            group by s.id, s.name, c.color, s.is_default, s.icon, c.icon
            having min(e.date) >= :start
            order by total desc, s.name
            """,
            userId, start, end,
        ).findList().map { it.toCategory(totalExpenses) }
    }

    /**
     * The title logged most often, matched regardless of case and surrounding spaces, and
     * shown in its most frequent spelling.
     */
    private fun goToPlace(userId: Long, start: LocalDate, end: LocalDate): WrappedPlace? =
        query(
            """
            select mode() within group (order by trim(title)) as title, count(*) as cnt, sum(amount) as total
            from expenses
            where user_id = :userId and date >= :start and date < :end and type = 'EXPENSE'
              and trim(title) <> ''
            group by lower(trim(title))
            having count(*) >= 2
            order by cnt desc, total desc, title
            limit 1
            """,
            userId, start, end,
        ).findList().firstOrNull()?.let {
            WrappedPlace(title = it.getString("title"), count = it.getLong("cnt").toInt(), total = it.getBigDecimal("total"))
        }

    private fun biggestExpense(userId: Long, start: LocalDate, end: LocalDate): WrappedExpense? =
        query(
            """
            select e.title as title, e.amount as amount, e.date as date,
              s.name as category_name, c.color as color,
              case when s.is_default then c.icon else s.icon end as icon
            from expenses e
            left join subcategories s on s.id = e.category_id
            left join categories c on c.id = s.parent_category_id
            where e.user_id = :userId and e.date >= :start and e.date < :end and e.type = 'EXPENSE'
            order by e.amount desc, e.date, e.id
            limit 1
            """,
            userId, start, end,
        ).findList().firstOrNull()?.let {
            WrappedExpense(
                title = it.getString("title"),
                amount = it.getBigDecimal("amount"),
                date = it.getDate("date").toLocalDate(),
                categoryName = it.getString("category_name"),
                color = it.getString("color"),
                icon = it.getString("icon"),
            )
        }

    private fun busiestWeekday(userId: Long, start: LocalDate, end: LocalDate): WrappedWeekday? =
        query(
            """
            select cast(extract(isodow from date) as int) as dow, sum(amount) as total
            from expenses
            where user_id = :userId and date >= :start and date < :end and type = 'EXPENSE'
            group by dow
            order by total desc, dow
            limit 1
            """,
            userId, start, end,
        ).findList().firstOrNull()?.let {
            WrappedWeekday(dayOfWeek = it.getInteger("dow"), total = it.getBigDecimal("total"))
        }

    /** Expenses per month, for the months that have any. */
    private fun monthTotals(userId: Long, start: LocalDate, end: LocalDate): List<WrappedMonth> =
        query(
            """
            select cast(extract(month from date) as int) as month, sum(amount) as total
            from expenses
            where user_id = :userId and date >= :start and date < :end and type = 'EXPENSE'
            group by month
            """,
            userId, start, end,
        ).findList().map { WrappedMonth(month = it.getInteger("month"), total = it.getBigDecimal("total")) }

    /**
     * The longest gap between two days with an expense. Gaps before the first and after
     * the last are left out: they say more about when the user started or stopped logging.
     */
    private fun longestNoSpendStreak(userId: Long, start: LocalDate, end: LocalDate): WrappedStreak? {
        val days = query(
            """
            select distinct date as date
            from expenses
            where user_id = :userId and date >= :start and date < :end and type = 'EXPENSE'
            order by date
            """,
            userId, start, end,
        ).findList().map { it.getDate("date").toLocalDate() }
        return longestGap(days)
    }

    private fun topTag(userId: Long, start: LocalDate, end: LocalDate): WrappedTag? =
        query(
            """
            select t.label as label, sum(e.amount) as total, count(*) as cnt
            from expenses e
            join expense_tag et on et.expense_id = e.id
            join tags t on t.id = et.tag_id
            where e.user_id = :userId and e.date >= :start and e.date < :end and e.type = 'EXPENSE'
            group by t.id, t.label
            order by total desc, t.label
            limit 1
            """,
            userId, start, end,
        ).findList().firstOrNull()?.let {
            WrappedTag(label = it.getString("label"), total = it.getBigDecimal("total"), count = it.getLong("cnt").toInt())
        }

    private fun wealth(userId: Long, year: Int): WrappedWealth? {
        val trend = accountService.trendByUserByYear(userId)
        val current = trend.firstOrNull { it.year == year } ?: return null
        val previous = trend.firstOrNull { it.year == year - 1 }
        val startBalance = previous?.balance ?: BigDecimal.ZERO
        val contributions = (current.contributions ?: BigDecimal.ZERO) - (previous?.contributions ?: BigDecimal.ZERO)
        return WrappedWealth(
            startBalance = startBalance,
            endBalance = current.balance,
            contributions = contributions,
            growth = current.balance - startBalance - contributions,
        )
    }

    private fun query(sql: String, userId: Long, start: LocalDate, end: LocalDate): SqlQuery {
        val query = DB.sqlQuery(sql.trimIndent()).setParameter("userId", userId)
        if (sql.contains(":start")) query.setParameter("start", start)
        if (sql.contains(":end")) query.setParameter("end", end)
        return query
    }

    private fun SqlRow.toCategory(totalExpenses: BigDecimal): WrappedCategory {
        val total = getBigDecimal("total")
        return WrappedCategory(
            id = getLong("id"),
            name = getString("name"),
            color = getString("color") ?: "",
            icon = getString("icon") ?: "",
            total = total,
            share = if (totalExpenses.signum() > 0) total.divide(totalExpenses, 4, RoundingMode.HALF_UP).toDouble() else 0.0,
        )
    }
}

/** The longest run of days between two consecutive [days] (sorted), or null if there's none. */
fun longestGap(days: List<LocalDate>): WrappedStreak? =
    days.zipWithNext()
        .filter { (before, after) -> ChronoUnit.DAYS.between(before, after) > 1 }
        .maxByOrNull { (before, after) -> ChronoUnit.DAYS.between(before, after) }
        ?.let { (before, after) ->
            WrappedStreak(
                days = ChronoUnit.DAYS.between(before, after).toInt() - 1,
                start = before.plusDays(1),
                end = after.minusDays(1),
            )
        }

/** The first persona whose rule the year matches. */
fun persona(
    income: BigDecimal,
    expenses: BigDecimal,
    topCategory: WrappedCategory?,
    streak: WrappedStreak?,
    goToPlace: WrappedPlace?,
): WrappedPersona {
    val savingsRate = if (income.signum() > 0) (income - expenses).divide(income, 4, RoundingMode.HALF_UP) else null
    return when {
        savingsRate != null && savingsRate >= SAVER_MIN_RATE -> WrappedPersona(PersonaKey.SAVER)
        topCategory != null && topCategory.share >= CATEGORY_LOVER_MIN_SHARE ->
            WrappedPersona(PersonaKey.CATEGORY_LOVER, topCategory.name)
        streak != null && streak.days >= MINIMALIST_MIN_STREAK -> WrappedPersona(PersonaKey.MINIMALIST)
        goToPlace != null && goToPlace.count >= REGULAR_MIN_VISITS -> WrappedPersona(PersonaKey.REGULAR, goToPlace.title)
        else -> WrappedPersona(PersonaKey.BALANCED)
    }
}
