package com.mermela.kotlincouroutines.feature.characters.presentation.model

import com.mermela.kotlincouroutines.core.common.AppError
import org.junit.Assert.assertEquals
import org.junit.Test

class UiMapperTest {

    @Test
    fun `NetworkUnavailable maps to user-friendly message`() {
        assertEquals("No internet connection", AppError.NetworkUnavailable.toUserMessage())
    }

    @Test
    fun `Timeout maps to user-friendly message`() {
        assertEquals("Request timed out", AppError.Timeout.toUserMessage())
    }

    @Test
    fun `NotFound maps to user-friendly message`() {
        assertEquals("Not found", AppError.NotFound.toUserMessage())
    }

    @Test
    fun `RateLimited maps to user-friendly message`() {
        assertEquals("Too many requests, try again later", AppError.RateLimited.toUserMessage())
    }

    @Test
    fun `ServerError maps to user-friendly message with code`() {
        assertEquals("Server error (503)", AppError.ServerError(503).toUserMessage())
    }

    @Test
    fun `Unknown with message maps correctly`() {
        assertEquals("Parse error", AppError.Unknown("Parse error").toUserMessage())
    }

    @Test
    fun `Unknown with null message maps to fallback`() {
        assertEquals("Something went wrong", AppError.Unknown(null).toUserMessage())
    }
}
