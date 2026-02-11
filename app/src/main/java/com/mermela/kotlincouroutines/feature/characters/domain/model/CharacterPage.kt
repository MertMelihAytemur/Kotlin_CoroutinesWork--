package com.mermela.kotlincouroutines.feature.characters.domain.model

data class CharacterPage(
    val characters: List<Character>,
    val nextPage: Int?,
    val totalPages: Int,
)
