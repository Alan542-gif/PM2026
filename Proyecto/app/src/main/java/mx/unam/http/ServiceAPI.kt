package mx.unam.http
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Url
import mx.unam.model.ModeloDog

interface ServiceAPI {
    @GET
    suspend fun getBreedbyDogs(@Url url: String): Response<ModeloDog>
}