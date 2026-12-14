package com.xavierclavel.config

import com.xavierclavel.plugins.RedisService
import com.xavierclavel.services.AccountReportService
import com.xavierclavel.services.AccountService
import com.xavierclavel.services.AuthService
import com.xavierclavel.services.CategoryService
import com.xavierclavel.services.EncryptionService
import com.xavierclavel.services.ExpenseService
import com.xavierclavel.services.InvestmentService
import com.xavierclavel.services.RecurringExpenseService
import com.xavierclavel.services.SubcategoryService
import com.xavierclavel.services.SummaryService
import com.xavierclavel.services.TagService
import com.xavierclavel.services.TrendService
import com.xavierclavel.services.UserService
import com.xavierclavel.services.WrappedService
import org.koin.dsl.module

val config = prodConfig()
val koinModules = module {
    single { UserService() }
    single { AuthService() }
    single { RedisService(getProperty("redis.url", "redis://:${config.redis.password}@${config.redis.hostname}:${config.redis.port}")) }
    single { config }
    single { EncryptionService() }
    single { AuthService() }
    single { CategoryService() }
    single { SubcategoryService() }
    single { ExpenseService() }
    single { TagService() }
    single { RecurringExpenseService() }
    single { SummaryService() }
    single { TrendService() }
    single { AccountService() }
    single { AccountReportService() }
    single { InvestmentService() }
    single { WrappedService() }
}