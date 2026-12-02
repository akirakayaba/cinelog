package com.example.cinelog.data

import com.example.cinelog.data.local.Movie
import com.example.cinelog.data.remote.MovieResponse
import com.example.cinelog.data.remote.RetrofitClient
import com.example.cinelog.data.remote.TmdbApi
import com.example.cinelog.data.remote.toMovie

data class MoviePage(val movies: List<Movie>, val page: Int, val totalPages: Int)

class MovieRepository(
    private val api: TmdbApi = RetrofitClient.api
) {
    private fun MovieResponse.toPage() =
        MoviePage(results.map { it.toMovie() }, page, totalPages)

    suspend fun getTrending(page: Int) = api.getTrending(page).toPage()
    suspend fun getPopular(page: Int) = api.getPopular(page).toPage()
    suspend fun getNowPlaying(page: Int) = api.getNowPlaying(page).toPage()
    suspend fun searchMovies(query: String, page: Int) = api.searchMovies(query, page).toPage()
}