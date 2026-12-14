package com.xavierclavel.routes

import com.xavierclavel.exceptions.BadRequestCause
import com.xavierclavel.exceptions.BadRequestException
import com.xavierclavel.plugins.RedisService
import com.xavierclavel.services.WrappedService
import com.xavierclavel.utils.WRAPPED_URL
import com.xavierclavel.utils.getSessionUserId
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

fun Route.setupWrappedController() = route(WRAPPED_URL) {
    val wrappedService: WrappedService by inject()
    val redisService: RedisService by inject()

    // The years the user can open a Wrapped for today: the one in season, if it has enough data.
    get("available") {
        val sessionUserId = getSessionUserId(redisService)
        call.respond(wrappedService.availableYears(sessionUserId))
    }

    get("{year}") {
        val year = call.parameters["year"]?.toIntOrNull() ?: throw BadRequestException(BadRequestCause.INVALID_REQUEST)
        val sessionUserId = getSessionUserId(redisService)
        call.respond(wrappedService.wrappedOfYear(sessionUserId, year))
    }
}
