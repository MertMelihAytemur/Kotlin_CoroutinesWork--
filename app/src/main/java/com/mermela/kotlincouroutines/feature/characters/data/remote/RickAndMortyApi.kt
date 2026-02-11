package com.mermela.kotlincouroutines.feature.characters.data.remote

import com.mermela.kotlincouroutines.feature.characters.data.remote.dto.CharacterDto
import com.mermela.kotlincouroutines.feature.characters.data.remote.dto.CharacterPageDto
import com.mermela.kotlincouroutines.feature.characters.data.remote.dto.EpisodeDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RickAndMortyApi {

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("name") name: String? = null,
        @Query("status") status: String? = null,
        @Query("gender") gender: String? = null,
    ): CharacterPageDto

    @GET("character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto

    // Batch endpoint: /episode/1,2,3 returns a list
    @GET("episode/{ids}")
    suspend fun getEpisodes(@Path("ids") ids: String): List<EpisodeDto>

    // Single episode endpoint returns a single object, not a list
    @GET("episode/{id}")
    suspend fun getEpisode(@Path("id") id: Int): EpisodeDto

    companion object {
        const val BASE_URL = "https://rickandmortyapi.com/api/"
    }
}
