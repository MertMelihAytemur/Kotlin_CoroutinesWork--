package com.mermela.kotlincouroutines.feature.characters.domain.usecase

import com.mermela.kotlincouroutines.core.common.AppError
import com.mermela.kotlincouroutines.core.common.AppResult
import com.mermela.kotlincouroutines.core.common.DispatcherProvider
import com.mermela.kotlincouroutines.feature.characters.domain.model.Character
import com.mermela.kotlincouroutines.feature.characters.domain.model.Episode
import com.mermela.kotlincouroutines.feature.characters.domain.repository.CharacterRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class CharacterDetail(
    val character: Character,
    val episodes: List<Episode>,
    val failedEpisodeIds: List<Int>,
)

/**
 * Fetches character + episodes in parallel.
 * Uses supervisorScope so episode fetch failure doesn't cancel the character fetch.
 * Partial episode failure is acceptable — we show what we got.
 */
class GetCharacterDetailUseCase @Inject constructor(
    private val repository: CharacterRepository,
    private val dispatchers: DispatcherProvider,
) {
    suspend operator fun invoke(characterId: Int): AppResult<CharacterDetail> {
        return withContext(dispatchers.io) {
            // supervisorScope: if episode fetch fails, character result is still usable
            supervisorScope {
                val characterDeferred = async { repository.getCharacter(characterId) }

                val characterResult = characterDeferred.await()
                when (characterResult) {
                    is AppResult.Error -> return@supervisorScope characterResult
                    is AppResult.Success -> {
                        val character = characterResult.data
                        val episodeIds = character.episodeIds

                        if (episodeIds.isEmpty()) {
                            return@supervisorScope AppResult.Success(
                                CharacterDetail(character, emptyList(), emptyList())
                            )
                        }

                        val episodesResult = repository.getEpisodes(episodeIds)
                        val episodes = when (episodesResult) {
                            is AppResult.Success -> episodesResult.data
                            is AppResult.Error -> emptyList()
                        }

                        val loadedIds = episodes.map { it.id }.toSet()
                        val failedIds = episodeIds.filter { it !in loadedIds }

                        AppResult.Success(
                            CharacterDetail(character, episodes, failedIds)
                        )
                    }
                }
            }
        }
    }
}
