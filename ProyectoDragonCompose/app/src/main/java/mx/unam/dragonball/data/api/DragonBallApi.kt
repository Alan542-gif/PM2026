package mx.unam.dragonball.data.api

import mx.unam.dragonball.data.model.CharacterResponse
import retrofit2.Response
import retrofit2.http.GET
import mx.unam.dragonball.data.model.Character

interface DragonBallApi{
    @GET("api/characters")
    suspend fun getCharacters(): Response<CharacterResponse>

    @GET("api/characters")
    suspend fun searchCharacter(
        @retrofit2.http.Query("name") name: String
    ): Response<List<Character>>

}