package com.mermela.kotlincouroutines.feature.characters.domain.usecase

import com.mermela.kotlincouroutines.core.common.AppResult
import com.mermela.kotlincouroutines.core.common.retryWithBackoff
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterFilter
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterPage
import com.mermela.kotlincouroutines.feature.characters.domain.repository.CharacterRepository
import javax.inject.Inject

/**
 * Wraps character search with retry logic for transient failures.
 * The ViewModel applies debounce + distinctUntilChanged on the query Flow
 * before calling this use case, so we only handle retry here.
 */
class SearchCharactersUseCase @Inject constructor(
    private val repository: CharacterRepository,
) {
    suspend operator fun invoke(query: String, page: Int): AppResult<CharacterPage> {
        val filter = CharacterFilter(name = query)
        return retryWithBackoff(maxRetries = 2) {
            repository.getCharacters(page, filter)
        }
    }
}
