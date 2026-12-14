package com.xavierclavel.bankable.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.xavierclavel.bankable.accounts.AccountEditScreen
import com.xavierclavel.bankable.accounts.AccountListScreen
import com.xavierclavel.bankable.accounts.AccountReportEditScreen
import com.xavierclavel.bankable.accounts.AccountTransferEditScreen
import com.xavierclavel.bankable.accounts.AccountViewScreen
import com.xavierclavel.bankable.accounts.AccountsViewModel
import com.xavierclavel.bankable.auth.AuthState
import com.xavierclavel.bankable.auth.AuthViewModel
import com.xavierclavel.bankable.auth.LoginScreen
import com.xavierclavel.bankable.auth.SignupScreen
import com.xavierclavel.bankable.categories.CategoriesViewModel
import com.xavierclavel.bankable.categories.CategoryEditScreen
import com.xavierclavel.bankable.categories.CategoryListScreen
import com.xavierclavel.bankable.categories.CategoryViewScreen
import com.xavierclavel.bankable.categories.ColorPickerScreen
import com.xavierclavel.bankable.categories.IconPickerScreen
import com.xavierclavel.bankable.categories.SubcategoryEditScreen
import com.xavierclavel.bankable.categories.SubcategoryViewScreen
import com.xavierclavel.bankable.expenses.ExpenseEditScreen
import com.xavierclavel.bankable.expenses.ExpenseFilterScreen
import com.xavierclavel.bankable.expenses.ExpenseListScreen
import com.xavierclavel.bankable.expenses.ExpensesViewModel
import com.xavierclavel.bankable.expenses.SubcategoryPickerScreen
import com.xavierclavel.bankable.expenses.TagPickerScreen
import com.xavierclavel.bankable.recurring.RecurringExpenseEditScreen
import com.xavierclavel.bankable.recurring.RecurringExpenseListScreen
import com.xavierclavel.bankable.recurring.RecurringExpensesViewModel
import com.xavierclavel.bankable.resources.Res
import com.xavierclavel.bankable.resources.nav_accounts
import com.xavierclavel.bankable.resources.nav_categories
import com.xavierclavel.bankable.resources.nav_home
import com.xavierclavel.bankable.resources.nav_summary
import com.xavierclavel.bankable.resources.nav_trends
import com.xavierclavel.bankable.settings.SettingsScreen
import com.xavierclavel.bankable.summary.SummaryScreen
import com.xavierclavel.bankable.summary.SummaryViewModel
import com.xavierclavel.bankable.tags.TagEditScreen
import com.xavierclavel.bankable.tags.TagListScreen
import com.xavierclavel.bankable.tags.TagViewScreen
import com.xavierclavel.bankable.tags.TagsViewModel
import com.xavierclavel.bankable.trends.TrendsScreen
import com.xavierclavel.bankable.trends.TrendsViewModel
import com.xavierclavel.bankable.wrapped.WrappedScreen
import com.xavierclavel.bankable.wrapped.WrappedViewModel
import com.xavierclavel.bankable.ui.theme.Mint
import com.xavierclavel.bankable.ui.theme.MintContainer
import com.xavierclavel.bankable.ui.theme.NightBackground
import com.xavierclavel.bankable.ui.theme.NightDivider
import com.xavierclavel.bankable.ui.theme.NightTextSecondary
import org.jetbrains.compose.resources.stringResource

private val TOP_LEVEL_ROUTES = setOf("home", "categories", "summary", "trends", "accounts")

@Composable
fun AppNavigation(authViewModel: AuthViewModel = viewModel()) {
    val authState by authViewModel.authState.collectAsState()

    when (authState) {
        AuthState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        AuthState.Authenticated -> MainNavGraph(authViewModel)
        is AuthState.Unauthenticated -> AuthNavGraph(
            authViewModel,
            authState as AuthState.Unauthenticated,
        )
    }
}

@Composable
private fun AuthNavGraph(authViewModel: AuthViewModel, authState: AuthState.Unauthenticated) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                authState = authState,
                onLogin = { email, password -> authViewModel.login(email, password) },
                onGoogleSignIn = { idToken, onError -> authViewModel.loginWithGoogle(idToken, onError) },
                onNavigateToSignup = { navController.navigate("signup") },
            )
        }
        composable("signup") {
            SignupScreen(
                onSignup = { email, password, onSuccess, onError ->
                    authViewModel.signup(email, password, onSuccess, onError)
                },
                onGoogleSignIn = { idToken, onError -> authViewModel.loginWithGoogle(idToken, onError) },
                onNavigateToLogin = {
                    navController.navigate("login") { popUpTo("login") { inclusive = true } }
                },
            )
        }
    }
}

// Holds the session-scoped ViewModels. Cleared when the authenticated graph
// leaves composition (logout), so a new login rebuilds them with fresh data
// instead of reusing the previous account's cached state.
private class SessionViewModelStoreOwner : ViewModelStoreOwner {
    override val viewModelStore = ViewModelStore()
    fun clear() = viewModelStore.clear()
}

@Composable
private fun MainNavGraph(authViewModel: AuthViewModel) {
    val sessionOwner = remember { SessionViewModelStoreOwner() }
    DisposableEffect(sessionOwner) {
        onDispose { sessionOwner.clear() }
    }
    CompositionLocalProvider(LocalViewModelStoreOwner provides sessionOwner) {
        MainNavGraphContent(authViewModel)
    }
}

@Composable
private fun MainNavGraphContent(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val categoriesViewModel: CategoriesViewModel = viewModel()
    val expensesViewModel: ExpensesViewModel = viewModel()
    val accountsViewModel: AccountsViewModel = viewModel()
    val summaryViewModel: SummaryViewModel = viewModel()
    val trendsViewModel: TrendsViewModel = viewModel()
    val tagsViewModel: TagsViewModel = viewModel()
    val recurringExpensesViewModel: RecurringExpensesViewModel = viewModel()
    val wrappedViewModel: WrappedViewModel = viewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = NightBackground,
        bottomBar = {
            if (currentRoute in TOP_LEVEL_ROUTES) {
                BottomNavBar(navController, currentRoute)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable("home") {
                ExpenseListScreen(
                    expensesViewModel,
                    categoriesViewModel,
                    tagsViewModel,
                    wrappedViewModel,
                    navController,
                )
            }
            composable("tags") {
                TagListScreen(tagsViewModel, navController)
            }
            composable("tag/view") {
                TagViewScreen(tagsViewModel, expensesViewModel, categoriesViewModel, navController)
            }
            composable("tag/edit") {
                TagEditScreen(tagsViewModel, navController)
            }
            composable("recurring") {
                RecurringExpenseListScreen(recurringExpensesViewModel, categoriesViewModel, navController)
            }
            composable("recurring/edit") {
                RecurringExpenseEditScreen(
                    recurringExpensesViewModel,
                    tagsViewModel,
                    navController,
                    onExpenseCreated = {
                        expensesViewModel.refresh()
                        tagsViewModel.loadTags()
                    },
                )
            }
            composable("recurring/subcategory-picker") {
                SubcategoryPickerScreen(
                    selectedType = recurringExpensesViewModel.selectedType,
                    selectedId = recurringExpensesViewModel.selectedSubcategory?.id,
                    onPick = recurringExpensesViewModel::setSelectedSubcategory,
                    categoriesViewModel = categoriesViewModel,
                    navController = navController,
                )
            }
            composable("recurring/tag-picker") {
                TagPickerScreen(
                    selectedIds = recurringExpensesViewModel.selectedTagIds,
                    onToggle = recurringExpensesViewModel::toggleTag,
                    tagsViewModel = tagsViewModel,
                    navController = navController,
                )
            }
            composable("settings") {
                SettingsScreen(
                    navController,
                    onLogout = { authViewModel.logout() },
                    onDeleteAccount = { onError -> authViewModel.deleteAccount(onError) },
                )
            }
            composable("expense/edit") {
                ExpenseEditScreen(expensesViewModel, tagsViewModel, navController)
            }
            composable("expense/subcategory-picker") {
                SubcategoryPickerScreen(
                    selectedType = expensesViewModel.selectedType,
                    selectedId = expensesViewModel.selectedSubcategory?.id,
                    onPick = expensesViewModel::setSelectedSubcategory,
                    categoriesViewModel = categoriesViewModel,
                    navController = navController,
                )
            }
            composable("expense/tag-picker") {
                TagPickerScreen(
                    selectedIds = expensesViewModel.selectedTagIds,
                    onToggle = expensesViewModel::toggleTag,
                    tagsViewModel = tagsViewModel,
                    navController = navController,
                )
            }
            composable("expense/filter") {
                ExpenseFilterScreen(expensesViewModel, categoriesViewModel, tagsViewModel, navController)
            }
            composable("categories") {
                CategoryListScreen(categoriesViewModel, navController)
            }
            composable("category/view") {
                CategoryViewScreen(categoriesViewModel, expensesViewModel, tagsViewModel, navController)
            }
            composable("category/edit") {
                CategoryEditScreen(categoriesViewModel, navController)
            }
            composable("subcategory/edit") {
                SubcategoryEditScreen(categoriesViewModel, navController)
            }
            composable("subcategory/view") {
                SubcategoryViewScreen(categoriesViewModel, expensesViewModel, tagsViewModel, navController)
            }
            composable("color/picker") {
                ColorPickerScreen(categoriesViewModel, navController)
            }
            composable("icon/picker") {
                IconPickerScreen(categoriesViewModel, navController)
            }
            composable("summary") {
                SummaryScreen(summaryViewModel, categoriesViewModel, expensesViewModel, wrappedViewModel, navController)
            }
            composable("wrapped") {
                WrappedScreen(wrappedViewModel, navController)
            }
            composable("trends") {
                TrendsScreen(trendsViewModel, categoriesViewModel)
            }
            composable("accounts") {
                AccountListScreen(accountsViewModel, navController)
            }
            composable("account/view") {
                AccountViewScreen(accountsViewModel, navController)
            }
            composable("account/edit") {
                AccountEditScreen(accountsViewModel, navController)
            }
            composable("account/report/edit") {
                AccountReportEditScreen(accountsViewModel, navController)
            }
            composable("account/transfer/edit") {
                AccountTransferEditScreen(accountsViewModel, navController)
            }
        }
    }
}

@Composable
private fun BottomNavBar(navController: NavController, currentRoute: String?) {
    val items = listOf(
        Triple("home", Icons.Outlined.Home, Res.string.nav_home),
        Triple("categories", Icons.Outlined.GridView, Res.string.nav_categories),
        Triple("summary", Icons.Outlined.PieChart, Res.string.nav_summary),
        Triple("trends", Icons.AutoMirrored.Outlined.TrendingUp, Res.string.nav_trends),
        Triple("accounts", Icons.Outlined.AccountBalance, Res.string.nav_accounts),
    )
    Column(Modifier.fillMaxWidth().background(NightBackground)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(NightDivider))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 10.dp),
        ) {
            items.forEach { (route, icon, label) ->
                val selected = currentRoute == route
                val tint = if (selected) Mint else NightTextSecondary
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { navController.navigateTopLevel(route) }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) MintContainer else Color.Transparent)
                            .padding(horizontal = 18.dp, vertical = 6.dp),
                    ) {
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = tint,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun NavController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
