package com.mermela.kotlincouroutines.feature.characters.domain.usecase

import com.mermela.kotlincouroutines.core.common.AppError
import com.mermela.kotlincouroutines.core.common.AppResult
import com.mermela.kotlincouroutines.feature.characters.domain.model.Character
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterFilter
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterPage
import com.mermela.kotlincouroutines.feature.characters.domain.model.CharacterStatus
import com.mermela.kotlincouroutines.feature.characters.domain.model.Episode
import com.mermela.kotlincouroutines.feature.characters.domain.model.Location
import com.mermela.kotlincouroutines.feature.characters.domain.repository.CharacterRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchCharactersUseCaseTest {

    private fun fakeCharacter(id: Int, name: String) = Character(
        id = id,
        name = name,
        status = CharacterStatus.ALIVE,
        species = "Human",
        type = "",
        gender = "Male",
        image = "",
        origin = Location("Earth", ""),
        location = Location("Earth", ""),
        episodeIds = emptyList(),
    )

    @Test
    fun `invoke returns success when repository succeeds`() = runTest {
        val expectedPage = CharacterPage(
            characters = listOf(fakeCharacter(1, "Rick")),
            nextPage = null,
            totalPages = 1,
        )
        val repo = object : CharacterRepository {
            override suspend fun getCharacters(page: Int, filter: CharacterFilter): AppResult<CharacterPage> {
                assertEquals("Rick", filter.name)
                assertEquals(1, page)
                return AppResult.Success(expectedPage)
            }
            override suspend fun getCharacter(id: Int) = throw NotImplementedError()
            override suspend fun getEpisodes(ids: List<Int>) = throw NotImplementedError()
        }

        val useCase = SearchCharactersUseCase(repo)
        val result = useCase("Rick", 1)

        assertTrue(result is AppResult.Success)
        assertEquals(expectedPage, (result as AppResult.Success).data)
    }

    @Test
    fun `invoke returns error when repository fails with non-retryable error`() = runTest {
        var callCount = 0
        val repo = object : CharacterRepository {
            override suspend fun getCharacters(page: Int, filter: CharacterFilter): AppResult<CharacterPage> {
                callCount++
                return AppResult.Error(AppError.NotFound)
            }
            override suspend fun getCharacter(id: Int) = throw NotImplementedError()
            override suspend fun getEpisodes(ids: List<Int>) = throw NotImplementedError()
        }

        val useCase = SearchCharactersUseCase(repo)
        val result = useCase("xyz", 1)

        assertTrue(result is AppResult.Error)
        assertEquals(AppError.NotFound, (result as AppResult.Error).error)
        // NotFound is not retryable, so it should only be called once
        assertEquals(1, callCount)
    }
}
