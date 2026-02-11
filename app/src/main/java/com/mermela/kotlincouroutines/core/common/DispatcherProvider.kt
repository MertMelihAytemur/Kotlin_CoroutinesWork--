package com.mermela.kotlincouroutines.core.common

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Abstraction over dispatchers so tests can inject TestDispatcher.
 * Domain layer depends on this interface, not on Dispatchers.IO directly.
 */
interface DispatcherProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}
