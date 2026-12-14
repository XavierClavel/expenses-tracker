# Bankable Wrapped: plan

A year-in-review story for each user, inspired by Spotify Wrapped: a full-screen sequence
of bold cards ("You spent 1 234 € at Carrefour, 87 times"), ending on a summary card the
user can share as an image.

## Goals and non-goals

**Goals**
- One endpoint that computes every stat for a year in a single call.
- A full-screen story player in the app, with tap and auto-advance navigation, built from
  the existing Night desk palette.
- A shareable closing card.
- English and French, like the rest of the app.

**Non-goals for v1**
- Push notifications or a launch campaign.
- Multi-currency conversion. Amounts are summed as-is, the same assumption
  `SummaryService` already makes.
- Storing snapshots. Wrapped is computed on demand from expenses that already exist.

## Content: the cards

Each card is backed by one field of the response and is skipped when that field is null
(not enough data, no previous year, and so on). Order matters: start light, build up,
finish on the summary.

| # | Card | Stat | Source |
|---|------|------|--------|
| 1 | Intro | "Your 2026 in money", number of transactions logged | `count(*)` over the year |
| 2 | Money in, money out | Total income, total expenses | reuse `SummaryService.summary` |
| 3 | What you kept | Net savings, savings rate, change vs previous year | derived from 2, plus previous year |
| 4 | Top category | Parent category with the most spending, its share, its color and icon | group by `subcategories.parent_category_id` |
| 5 | Top 5 subcategories | Ranked list with shares, drawn with `ShareBar` | group by subcategory |
| 6 | Your go-to place | Most frequent expense title: count and total | group by `lower(trim(title))` |
| 7 | The big one | Largest single expense: title, amount, date, subcategory | `order by amount desc limit 1` |
| 8 | Your new obsession | Subcategory furthest above its 5-year mean | reuse `SummaryService.outliersOfYear`, take the first |
| 9 | Something new | Subcategories with spending this year and never before | `min(date)` per subcategory falls in the year |
| 10 | Your rhythm | Most expensive weekday, most and least expensive month | `extract(dow)` and `date_trunc('month')` |
| 11 | No-spend streak | Longest run of days without an expense | distinct expense days, gaps computed in Kotlin |
| 12 | Top tag | Tag with the highest total | `expense_tag` join |
| 13 | Your wealth | Start vs end balance across accounts, contributions, interest earned | reuse `AccountService.trendByUserByYear` |
| 14 | Your persona | A label picked by rules from the stats above (see below) | computed in the backend |
| 15 | Summary | The 5 headline numbers on one card, with a share button | the fields above |

**Persona rules** (first match wins, kept in one backend function so the wording can
change without an app release):
- Savings rate ≥ 30 % → "The Saver"
- Top category takes ≥ 35 % of spending → "The <category> lover"
- Streak ≥ 14 days → "The Minimalist"
- Go-to place visited ≥ 100 times → "The Regular"
- Otherwise → "The Balanced"

The backend returns a persona key (`SAVER`, `CATEGORY_LOVER`, …) and its parameter (the
category name), and the app turns it into localized text. That keeps translations in
`strings.xml`.

## Backend (`backend/`)

### API

`GET /wrapped/{year}`, authenticated like the other controllers.

- `200` with `WrappedDto` when the year has enough data.
- `404` when it doesn't: fewer than 30 expenses, or the year hasn't started. The app
  hides the entry point on 404.

`GET /wrapped/available` returns the list of years with a Wrapped, so the app can show
past years without trying each one.

### `WrappedDto` (sketch)

```kotlin
@Serializable
data class WrappedDto(
    val year: Int,
    val partial: Boolean,                 // the year is still in progress
    val transactionCount: Int,
    val totalIncome: BigDecimal,
    val totalExpenses: BigDecimal,
    val previousYear: YearTotalsDto?,     // null when there's no data for year - 1
    val topCategory: RankedCategoryDto?,
    val topSubcategories: List<RankedCategoryDto>,
    val goToPlace: GoToPlaceDto?,
    val biggestExpense: ExpenseOut?,
    val newObsession: SubcategoryOutlier?,
    val newSubcategories: List<SubcategoryOut>,
    val busiestWeekday: Int?,             // ISO 1..7
    val priciestMonth: MonthTotalDto?,
    val thriftiestMonth: MonthTotalDto?,
    val longestNoSpendStreak: StreakDto?,
    val topTag: TagOut?,
    val wealth: WealthDto?,               // null when the user has no accounts
    val persona: PersonaDto,
)
```

### Files

- `dtos/wrapped/WrappedDto.kt` and the small nested DTOs.
- `services/WrappedService.kt`: one method per stat, each a single aggregate query in the
  style of `SummaryService` (`DB.findDto` with native SQL), plus `wrappedOfYear()` that
  assembles them and `availableYears()`.
- `routes/WrappedController.kt`, registered in `config/ktorRoutes.kt` inside the
  `authenticate` block. Add `WRAPPED_URL` to `utils/URLs.kt`.
- Register `WrappedService` in `config/koinModules.kt`.
- Document both routes in `resources/openapi/documentation.yaml`.

No migration is needed: every stat comes from existing tables.

### Rules to get right

- **Date bounds.** Like `outliersOfYear`, never count past today. Future-dated expenses
  (recurring templates create them) would otherwise inflate the current year.
- **Uncategorized expenses.** `category` is nullable. Count them in totals and in the
  go-to place, but exclude them from category rankings.
- **Income vs expense.** Every ranking, streak and "biggest" stat uses `type = 'EXPENSE'`
  only.
- **Ties.** Break by amount, then by name, so results are stable between calls.
- **Cost.** About 12 aggregate queries on an indexed `(user_id, date)` range. That's fine
  on demand. If it gets slow, cache past years in Redis (`RedisService` already exists),
  since they rarely change.

### Tests

`test/kotlin/controllers/WrappedControllerTest.kt` and `utils/WrappedTestUtils.kt`,
following `SummaryControllerTest`:
- Builds the expected stats from a handful of seeded expenses.
- Returns 404 below the data threshold.
- Leaves `previousYear` null with no prior data.
- Ignores future-dated expenses.
- Excludes uncategorized expenses from rankings.
- Computes a streak across a month boundary.
- Can't read another user's data.

## App (`app/`)

### Structure

A new `wrapped/` feature package, following the existing feature shape:

- `api/WrappedApi.kt`: `apiGetWrapped(year)` and `apiGetWrappedYears()`.
- `model/WrappedDto.kt`: the client copy of the DTO.
- `wrapped/WrappedViewModel.kt`: loads one year, exposes `wrapped: StateFlow<WrappedDto?>`,
  `isLoading`, and the list of cards to show (nulls filtered out). Created in
  `MainNavGraphContent` with the other session-scoped ViewModels, so logout clears it.
- `wrapped/WrappedScreen.kt`: the story player.
- `wrapped/cards/*.kt`: one composable per card.
- `wrapped/Persona.kt`: maps a persona key to its string resource.

### Story player

- Full screen, with no bottom bar. Register `composable("wrapped")` in
  `AppNavigation.kt`, outside `TOP_LEVEL_ROUTES`.
- Segmented progress bar at the top, one segment per card. Each card auto-advances after
  about 6 seconds.
- Tap the right third to go forward, the left third to go back. Long-press pauses. A
  close button and the system back button leave the story.
- Built on `HorizontalPager` with user scroll disabled and paging driven by the timer and
  taps. This needs no new dependency.
- Motion: numbers count up with `animateFloatAsState`, list rows stagger in, and the intro
  and persona cards show confetti with Compottie, which is already in use in `EmptyState.kt`.
- Each card gets a full-bleed gradient. Start from the Night desk tokens
  (`Mint`, `TransferBlue`, `Danger`) and the top category's own color, and add a few
  bolder Wrapped-only colors to `ui/theme/Color.kt`.

### Entry points

1. **Summary screen, year view.** A "Your 2026 Wrapped" banner card at the top when
   `apiGetWrappedYears()` contains the selected year. Calls `wrappedViewModel.prepare(year)`,
   then navigates to `"wrapped"`.
2. **Home screen, in season.** From December 1 to January 31, the same banner shows for
   the year just ending or ended. Store "seen" for each year in `KeyValueStore` so it
   becomes a small chip after the first viewing.

### Sharing the summary card

- Capture the card offscreen with `rememberGraphicsLayer()` and `toImageBitmap()`, at a
  fixed 1080×1920 story size.
- Add a new `expect fun shareImage(png: ByteArray, title: String)` in `platform/`:
  - Android: write to `cacheDir`, expose it through a `FileProvider` declared in the
    manifest, and send an `ACTION_SEND` intent.
  - iOS: `UIActivityViewController` presented from the root view controller.
- PNG encoding is platform-specific too: Android uses `asAndroidBitmap().compress(...)`,
  and iOS uses Skia `Image.makeFromBitmap(...).encodeToData(PNG)`.
- **Privacy toggle.** The shared image shows percentages and rankings by default and
  hides absolute amounts. A switch shows the amounts.

### Strings

Every card's text goes into `values/strings.xml` and `values-fr/strings.xml`, with
plurals for counts. Format numbers and dates with `platform/Formatting.kt`, never
`String.format`.

### Tests

`commonTest` for the pure logic: building the card list from a DTO with nulls, mapping
personas, and the player's state machine (next, previous, pause, end).

## Decisions

- **Season only.** A Wrapped opens from December 1 of its year to January 31 of the
  next, and never outside that window. The backend enforces it (`/wrapped/available` and
  `/wrapped/{year}` both answer as if there were no Wrapped out of season), so the app
  has no date logic of its own.
- **Wealth card: in.** Account balances are shown in the app. They are hidden on the
  shared image unless the user turns on "Show amounts".
- **Persona: in**, with the rules above.
- **Subscriptions: deferred.** They need generated expenses to link back to their
  recurring template.
- **One pull request** for backend and app, bumping both modules: backend `1.11.0`, app
  `1.15.0` (`24`). The backend must deploy before the app release reaches users. An app
  talking to an older backend treats the missing endpoint as "no Wrapped" and shows no
  entry point.

## Changes from the first draft

- The new obsession skips subcategories that are new this year. A new subcategory always
  runs above its mean, and it already has its own card.
- Confetti is drawn on a Canvas instead of a Lottie file, so no asset is needed.
- The shared image is the on-screen summary card, captured as is, not a fixed
  1080×1920 render.
