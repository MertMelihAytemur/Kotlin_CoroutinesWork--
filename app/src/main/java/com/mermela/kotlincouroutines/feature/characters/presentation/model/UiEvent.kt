package com.mermela.kotlincouroutines.feature.characters.presentation.model

/**
 * One-time UI events that should not be replayed on configuration change.
 * Delivered via Channel → receiveAsFlow (not SharedFlow) because:
 * - Channel guarantees delivery exactly once even if no collector is active at emission time
 *   (buffered), which fits navigation/snackbar events perfectly.
 * - SharedFlow with replay=0 would drop events emitted when no collector is active.
 */
sealed interface UiEvent {
    data class NavigateToDetail(val characterId: Int) : UiEvent
    data class ShowSnackbar(val message: String) : UiEvent
}
