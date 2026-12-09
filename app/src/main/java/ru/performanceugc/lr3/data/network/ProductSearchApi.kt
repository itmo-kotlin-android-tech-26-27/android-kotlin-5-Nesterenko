package ru.performanceugc.lr3.data.network

import retrofit2.http.GET
import retrofit2.http.Query

interface ProductSearchApi {
    @GET("products/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("limit") limit: Int = 10,
        @Query("select") fields: String = "id,title,brand,description,thumbnail",
    ): ProductSearchResponseDto
}
