package com.mermela.kotlincouroutines.feature.characters.presentation.model

import com.mermela.kotlincouroutines.core.common.AppError
import com.mermela.kotlincouroutines.feature.characters.domain.model.Character
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterStatus
import com.mermela.kotlincouroutines.feature.characters.domain.model.Episode

fun Character.toUiModel(): CharacterUiModel = CharacterUiModel(
    id = id,
    name = name,
    status = status.displayName(),
    statusColor = status.toStatusColor(),
    species = species,
    image = image,
)

fun Character.toDetailUiModel(): CharacterDetailUiModel = CharacterDetailUiModel(
    id = id,
    name = name,
    status = status.displayName(),
    statusColor = status.toStatusColor(),
    species = species,
    type = type.ifBlank { "—" },
    gender = gender,
    image = image,
    originName = origin.name,
    locationName = location.name,
)

fun Episode.toUiModel(): EpisodeUiModel = EpisodeUiModel(
    id = id,
    name = name,
    airDate = airDate,
    episode = episode,
)

fun AppError.toUserMessage(): String = when (this) {
    is AppError.NetworkUnavailable -> "No internet connection"
    is AppError.Timeout -> "Request timed out"
    is AppError.NotFound -> "Not found"
    is AppError.RateLimited -> "Too many requests, try again later"
    is AppError.ServerError -> "Server error ($code)"
    is AppError.Unknown -> message ?: "Something went wrong"
}

private fun CharacterStatus.displayName(): String = when (this) {
    CharacterStatus.ALIVE -> "Alive"
    CharacterStatus.DEAD -> "Dead"
    CharacterStatus.UNKNOWN -> "Unknown"
}

private fun CharacterStatus.toStatusColor(): StatusColor = when (this) {
    CharacterStatus.ALIVE -> StatusColor.GREEN
    CharacterStatus.DEAD -> StatusColor.RED
    CharacterStatus.UNKNOWN -> StatusColor.GRAY
}
