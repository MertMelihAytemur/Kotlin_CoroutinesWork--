package com.mermela.kotlincouroutines.feature.characters.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mermela.kotlincouroutines.core.common.AppResult
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterFilter
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterStatus
import com.mermela.kotlincouroutines.feature.characters.domain.usecase.GetCharactersUseCase
import com.mermela.kotlincouroutines.feature.characters.domain.usecase.SearchCharactersUseCase
import com.mermela.kotlincouroutines.feature.characters.presentation.model.CharacterListUiState
import com.mermela.kotlincouroutines.feature.characters.presentation.model.UiEvent
import com.mermela.kotlincouroutines.feature.characters.presentation.model.toUiModel
import com.mermela.kotlincouroutines.feature.characters.presentation.model.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val getCharacters: GetCharactersUseCase,
    private val searchCharacters: SearchCharactersUseCase,
) : ViewModel() {

    // Hot stream: survives configuration changes, UI collects this
    private val _uiState = MutableStateFlow(CharacterListUiState())
    val uiState: StateFlow<CharacterListUiState> = _uiState.asStateFlow()

    // Channel for one-time events — buffered so events aren't lost between config changes
    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Cold stream: search query changes trigger a new API call pipeline.
    // debounce prevents firing on every keystroke.
    // distinctUntilChanged avoids duplicate requests for the same query.
    // flatMapLatest cancels the previous in-flight search when a new query arrives.
    private val searchQuery = MutableStateFlow("")
    private val statusFilter = MutableStateFlow<CharacterStatus?>(null)

    init {
        observeSearchQuery()
        loadInitialPage()
    }

    private fun observeSearchQuery() {
        viewModelScope.launch {
            searchQuery
                .debounce(400L)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    // flatMapLatest: each new emission cancels the previous flow,
                    // so changing the query mid-request cancels the old network call.
                    flow {
                        _uiState.update { it.copy(isLoading = true, error = null, currentPage = 1) }
                        val result = if (query.isBlank()) {
                            getCharacters(1, CharacterFilter(status = statusFilter.value))
                        } else {
                            searchCharacters(query, 1)
                        }
                        emit(result)
                    }
                }
                .collect { result ->
                    when (result) {
                        is AppResult.Success -> {
                            val page = result.data
                            _uiState.update {
                                it.copy(
                                    characters = page.characters.map { c -> c.toUiModel() },
                                    isLoading = false,
                                    canLoadMore = page.nextPage != null,
                                    currentPage = 1,
                                    error = null,
                                )
                            }
                        }
                        is AppResult.Error -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = result.error.toUserMessage(),
                                    characters = emptyList(),
                                )
                            }
                        }
                    }
                }
        }
    }

    private fun loadInitialPage() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = getCharacters(1, CharacterFilter())) {
                is AppResult.Success -> {
                    val page = result.data
                    _uiState.update {
                        it.copy(
                            characters = page.characters.map { c -> c.toUiModel() },
                            isLoading = false,
                            canLoadMore = page.nextPage != null,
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

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQuery.value = query
    }

    fun onStatusFilterChanged(status: CharacterStatus?) {
        _uiState.update { it.copy(selectedStatus = status) }
        statusFilter.value = status
        // Re-trigger search with new filter
        searchQuery.value = _uiState.value.searchQuery
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoadingMore || !state.canLoadMore) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            val nextPage = state.currentPage + 1
            val filter = CharacterFilter(
                name = state.searchQuery,
                status = state.selectedStatus,
            )
            when (val result = getCharacters(nextPage, filter)) {
                is AppResult.Success -> {
                    val page = result.data
                    _uiState.update {
                        it.copy(
                            characters = it.characters + page.characters.map { c -> c.toUiModel() },
                            isLoadingMore = false,
                            canLoadMore = page.nextPage != null,
                            currentPage = nextPage,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoadingMore = false) }
                    _events.send(UiEvent.ShowSnackbar(result.error.toUserMessage()))
                }
            }
        }
    }

    fun onCharacterClicked(characterId: Int) {
        viewModelScope.launch {
            _events.send(UiEvent.NavigateToDetail(characterId))
        }
    }

    fun onRetry() {
        if (_uiState.value.searchQuery.isBlank()) {
            loadInitialPage()
        } else {
            searchQuery.value = _uiState.value.searchQuery
        }
    }
}
