package com.mermela.kotlincouroutines.feature.characters.data.repository

import com.mermela.kotlincouroutines.core.common.AppResult
import com.mermela.kotlincouroutines.core.common.DispatcherProvider
import com.mermela.kotlincouroutines.core.network.safeApiCall
import com.mermela.kotlincouroutines.feature.characters.data.remote.RickAndMortyApi
import com.mermela.kotlincouroutines.feature.characters.data.remote.mapper.toDomain
import com.mermela.kotlincouroutines.feature.characters.domain.model.Character
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterFilter
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterPage
import com.mermela.kotlincouroutines.feature.characters.domain.model.Episode
import com.mermela.kotlincouroutines.feature.characters.domain.repository.CharacterRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val api: RickAndMortyApi,
    private val dispatchers: DispatcherProvider,
) : CharacterRepository {

    override suspend fun getCharacters(page: Int, filter: CharacterFilter): AppResult<CharacterPage> {
        return withContext(dispatchers.io) {
            safeApiCall {
                api.getCharacters(
                    page = page,
                    name = filter.name.ifBlank { null },
                    status = filter.status?.name?.lowercase(),
                    gender = filter.gender?.lowercase(),
                ).toDomain()
            }
        }
    }

    override suspend fun getCharacter(id: Int): AppResult<Character> {
        return withContext(dispatchers.io) {
            safeApiCall { api.getCharacter(id).toDomain() }
        }
    }

    /**
     * Uses the batch endpoint when possible (/episode/1,2,3).
     * For a single episode, the API returns an object instead of an array,
     * so we call the single-episode endpoint in that case.
     */
    override suspend fun getEpisodes(ids: List<Int>): AppResult<List<Episode>> {
        if (ids.isEmpty()) return AppResult.Success(emptyList())

        return withContext(dispatchers.io) {
            safeApiCall {
                if (ids.size == 1) {
                    listOf(api.getEpisode(ids.first()).toDomain())
                } else {
                    val idsParam = ids.joinToString(",")
                    api.getEpisodes(idsParam).map { it.toDomain() }
                }
            }
        }
    }
}
