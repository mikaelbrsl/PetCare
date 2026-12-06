package br.edu.ifpb.petcare.data.remote

import retrofit2.http.GET

data class DogApiResponse(
    val message: String,
    val status: String
)

interface DogApiService {
    @GET("breeds/image/random")
    suspend fun getRandomDogImage(): DogApiResponse

    companion object {
        const val BASE_URL = "https://dog.ceo/api/"
    }
}
