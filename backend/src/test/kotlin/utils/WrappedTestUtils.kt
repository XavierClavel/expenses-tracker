package com.xavierclavel.utils

import com.xavierclavel.dtos.wrapped.WrappedDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlin.test.assertEquals

suspend fun HttpClient.getWrapped(year: Int): WrappedDto {
    this.get("$WRAPPED_URL/$year").apply {
        assertEquals(HttpStatusCode.OK, status)
        return Json.decodeFromString<WrappedDto>(bodyAsText())
    }
}

suspend fun HttpClient.assertWrappedNotFound(year: Int) {
    this.get("$WRAPPED_URL/$year").apply {
        assertEquals(HttpStatusCode.NotFound, status)
    }
}

suspend fun HttpClient.getWrappedYears(): List<Int> {
    this.get("$WRAPPED_URL/available").apply {
        assertEquals(HttpStatusCode.OK, status)
        return Json.decodeFromString<List<Int>>(bodyAsText())
    }
}
