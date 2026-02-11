package com.mermela.kotlincouroutines.feature.characters.data.remote.mapper

import com.mermela.kotlincouroutines.feature.characters.data.remote.dto.CharacterDto
import com.mermela.kotlincouroutines.feature.characters.data.remote.dto.CharacterPageDto
import com.mermela.kotlincouroutines.feature.characters.data.remote.dto.EpisodeDto
import com.mermela.kotlincouroutines.feature.characters.data.remote.dto.LocationDto
import com.mermela.kotlincouroutines.feature.characters.domain.model.Character
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterPage
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterStatus
import com.mermela.kotlincouroutines.feature.characters.domain.model.Episode
import com.mermela.kotlincouroutines.feature.characters.domain.model.Location

fun CharacterPageDto.toDomain(): CharacterPage {
    val nextPage = info.next?.let { url ->
        // URL looks like "https://rickandmortyapi.com/api/character?page=2"
        url.substringAfter("page=", "").toIntOrNull()
    }
    return CharacterPage(
        characters = results.map { it.toDomain() },
        nextPage = nextPage,
        totalPages = info.pages,
    )
}

fun CharacterDto.toDomain(): Character = Character(
    id = id,
    name = name,
    status = status.toCharacterStatus(),
    species = species,
    type = type,
    gender = gender,
    image = image,
    origin = origin.toDomain(),
    location = location.toDomain(),
    episodeIds = episode.mapNotNull { url ->
        url.substringAfterLast("/").toIntOrNull()
    },
)

fun LocationDto.toDomain(): Location = Location(name = name, url = url)

fun EpisodeDto.toDomain(): Episode = Episode(
    id = id,
    name = name,
    airDate = airDate,
    episode = episode,
)

private fun String.toCharacterStatus(): CharacterStatus = when (this.lowercase()) {
    "alive" -> CharacterStatus.ALIVE
    "dead" -> CharacterStatus.DEAD
    else -> CharacterStatus.UNKNOWN
}
