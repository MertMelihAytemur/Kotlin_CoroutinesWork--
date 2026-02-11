package com.mermela.kotlincouroutines.feature.characters.domain.usecase

import com.mermela.kotlincouroutines.core.common.AppResult
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterFilter
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterPage
import com.mermela.kotlincouroutines.feature.characters.domain.repository.CharacterRepository
import javax.inject.Inject

class GetCharactersUseCase @Inject constructor(
    private val repository: CharacterRepository,
) {
    suspend operator fun invoke(page: Int, filter: CharacterFilter): AppResult<CharacterPage> {
        return repository.getCharacters(page, filter)
    }
}
