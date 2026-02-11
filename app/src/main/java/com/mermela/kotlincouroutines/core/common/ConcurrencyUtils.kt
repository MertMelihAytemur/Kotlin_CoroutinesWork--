package com.mermela.kotlincouroutines.core.common

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/**
 * Runs [transform] on each element with bounded concurrency.
 * Uses a [Semaphore] to limit how many coroutines run in parallel,
 * preventing thread pool exhaustion on large lists (e.g., 40 episode fetches).
 *
 * Uses coroutineScope → structured concurrency: if the caller is cancelled,
 * all in-flight work is cancelled too.
 */
suspend fun <T, R> Iterable<T>.mapAsync(
    maxConcurrency: Int = 5,
    transform: suspend (T) -> R,
): List<R> = coroutineScope {
    val semaphore = Semaphore(maxConcurrency)
    map { item ->
        async {
            semaphore.withPermit {
                transform(item)
            }
        }
    }.awaitAll()
}
