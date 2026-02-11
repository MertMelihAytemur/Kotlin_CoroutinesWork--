package com.mermela.kotlincouroutines.feature.characters.domain.repository

import com.mermela.kotlincouroutines.core.common.AppResult
import com.mermela.kotlincouroutines.feature.characters.domain.model.Character
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterFilter
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterPage
import com.mermela.kotlincouroutines.feature.characters.domain.model.Episode

interface CharacterRepository {
    suspend fun getCharacters(page: Int, filter: CharacterFilter): AppResult<CharacterPage>
    suspend fun getCharacter(id: Int): AppResult<Character>
    suspend fun getEpisodes(ids: List<Int>): AppResult<List<Episode>>
}
