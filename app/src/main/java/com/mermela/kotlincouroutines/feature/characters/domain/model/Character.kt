package com.mermela.kotlincouroutines.feature.characters.domain.model

data class Character(
    val id: Int,
    val name: String,
    val status: CharacterStatus,
    val species: String,
    val type: String,
    val gender: String,
    val image: String,
    val origin: Location,
    val location: Location,
    val episodeIds: List<Int>,
)

data class Location(
    val name: String,
    val url: String,
)

enum class CharacterStatus {
    ALIVE, DEAD, UNKNOWN
}
