package com.mermela.kotlincouroutines.feature.characters.domain.model

data class CharacterFilter(
    val name: String = "",
    val status: CharacterStatus? = null,
    val gender: String? = null,
)
