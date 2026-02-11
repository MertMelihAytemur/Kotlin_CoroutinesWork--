package com.mermela.kotlincouroutines.core.common

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RetryUtilsTest {

    @Test
    fun `retryWithBackoff returns success on first try`() = runTest {
        var callCount = 0
        val result = retryWithBackoff(maxRetries = 3, initialDelayMs = 1) {
            callCount++
            AppResult.Success("ok")
        }

        assertTrue(result is AppResult.Success)
        assertEquals(1, callCount)
    }

    @Test
    fun `retryWithBackoff retries on transient error then succeeds`() = runTest {
        var callCount = 0
        val result = retryWithBackoff(maxRetries = 3, initialDelayMs = 1) {
            callCount++
            if (callCount < 3) {
                AppResult.Error(AppError.NetworkUnavailable)
            } else {
                AppResult.Success("recovered")
            }
        }

        assertTrue(result is AppResult.Success)
        assertEquals("recovered", (result as AppResult.Success).data)
        assertEquals(3, callCount)
    }

    @Test
    fun `retryWithBackoff does not retry non-retryable errors`() = runTest {
        var callCount = 0
        val result = retryWithBackoff(maxRetries = 3, initialDelayMs = 1) {
            callCount++
            AppResult.Error(AppError.NotFound)
        }

        assertTrue(result is AppResult.Error)
        assertEquals(1, callCount)
    }

    @Test
    fun `retryWithBackoff exhausts retries and returns last error`() = runTest {
        var callCount = 0
        val result = retryWithBackoff(maxRetries = 3, initialDelayMs = 1) {
            callCount++
            AppResult.Error(AppError.Timeout)
        }

        assertTrue(result is AppResult.Error)
        assertEquals(AppError.Timeout, (result as AppResult.Error).error)
        assertEquals(3, callCount)
    }
}
