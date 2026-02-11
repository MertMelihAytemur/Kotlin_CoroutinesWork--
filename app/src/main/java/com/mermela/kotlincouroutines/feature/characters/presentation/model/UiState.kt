package com.mermela.kotlincouroutines.feature.characters.presentation.model

import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterStatus

// -- Character List --

data class CharacterListUiState(
    val characters: List<CharacterUiModel> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: CharacterStatus? = null,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val canLoadMore: Boolean = true,
    val currentPage: Int = 1,
)

data class CharacterUiModel(
    val id: Int,
    val name: String,
    val status: String,
    val statusColor: StatusColor,
    val species: String,
    val image: String,
)

enum class StatusColor { GREEN, RED, GRAY }

// -- Character Detail --

data class CharacterDetailUiState(
    val isLoading: Boolean = true,
    val character: CharacterDetailUiModel? = null,
    val episodes: List<EpisodeUiModel> = emptyList(),
    val error: String? = null,
    val hasPartialEpisodeFailure: Boolean = false,
)

data class CharacterDetailUiModel(
    val id: Int,
    val name: String,
    val status: String,
    val statusColor: StatusColor,
    val species: String,
    val type: String,
    val gender: String,
    val image: String,
    val originName: String,
    val locationName: String,
)

data class EpisodeUiModel(
    val id: Int,
    val name: String,
    val airDate: String,
    val episode: String,
)
