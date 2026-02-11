package com.mermela.kotlincouroutines.feature.characters.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mermela.kotlincouroutines.app.navigation.CharacterDetailRoute
import com.mermela.kotlincouroutines.core.common.AppResult
import com.mermela.kotlincouroutines.feature.characters.domain.usecase.GetCharacterDetailUseCase
import com.mermela.kotlincouroutines.feature.characters.presentation.model.CharacterDetailUiState
import com.mermela.kotlincouroutines.feature.characters.presentation.model.UiEvent
import com.mermela.kotlincouroutines.feature.characters.presentation.model.toDetailUiModel
import com.mermela.kotlincouroutines.feature.characters.presentation.model.toUiModel
import com.mermela.kotlincouroutines.feature.characters.presentation.model.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCharacterDetail: GetCharacterDetailUseCase,
) : ViewModel() {

    private val characterId: Int = savedStateHandle.toRoute<CharacterDetailRoute>().characterId

    private val _uiState = MutableStateFlow(CharacterDetailUiState())
    val uiState: StateFlow<CharacterDetailUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadDetail()
    }

    /**
     * Loads character + episodes. The use case internally uses supervisorScope
     * so partial episode failure is handled gracefully.
     * When the user navigates away, viewModelScope is cancelled,
     * which cancels this coroutine and any in-flight network calls.
     */
    private fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = getCharacterDetail(characterId)) {
                is AppResult.Success -> {
                    val detail = result.data
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            character = detail.character.toDetailUiModel(),
                            episodes = detail.episodes.map { ep -> ep.toUiModel() },
                            hasPartialEpisodeFailure = detail.failedEpisodeIds.isNotEmpty(),
                        )
                    }
                    if (detail.failedEpisodeIds.isNotEmpty()) {
                        _events.send(
                            UiEvent.ShowSnackbar("Some episodes failed to load")
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.error.toUserMessage())
                    }
                }
            }
        }
    }

    fun onRetry() {
        loadDetail()
    }
}
