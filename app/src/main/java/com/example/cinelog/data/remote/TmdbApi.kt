package com.example.cinelog.data.remote

import retrofit2.http.*

interface TmdbApi {

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int
    ): MovieResponse

    @GET("trending/movie/week")
    suspend fun getTrending(@Query("page") page: Int): MovieResponse

    @GET("movie/popular")
    suspend fun getPopular(@Query("page") page: Int): MovieResponse

    @GET("movie/now_playing")
    suspend fun getNowPlaying(@Query("page") page: Int): MovieResponse
}