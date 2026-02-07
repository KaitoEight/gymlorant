package com.example.gymcustomaddon2.data
import retrofit2.http.GET
import retrofit2.http.Query
import com.google.gson.annotations.SerializedName

data class GiphyResponse(@SerializedName("data") val data: List<GiphyData>)
data class GiphyData(@SerializedName("images") val images: GiphyImages)
data class GiphyImages(@SerializedName("original") val original: GiphyOriginal)
data class GiphyOriginal(@SerializedName("url") val url: String)

interface GifApiService {
    @GET("v1/gifs/search")
    suspend fun searchGifs(
        @Query("api_key") apiKey: String,
        @Query("q") query: String,
        @Query("limit") limit: Int = 1
    ): GiphyResponse
}