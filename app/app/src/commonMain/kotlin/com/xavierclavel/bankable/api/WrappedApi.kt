package com.xavierclavel.bankable.api

import com.xavierclavel.bankable.model.WrappedDto
import io.ktor.client.call.body
import io.ktor.client.request.get

/** The years with a Wrapped open right now: the one in season, if it has enough data. */
suspend fun apiGetWrappedYears(): List<Int> =
    httpClient.get("$BASE_URL/wrapped/available") { authHeader() }.body()

suspend fun apiGetWrapped(year: Int): WrappedDto =
    httpClient.get("$BASE_URL/wrapped/$year") { authHeader() }.body()
