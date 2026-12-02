package com.example.cinelog.data.remote

import com.example.cinelog.data.local.Movie
import com.google.gson.annotations.SerializedName

data class MovieDto (
    val id: Int,
    val title: String,
    val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double?
)

fun MovieDto.toMovie() = Movie(
    id = id,
    title = title,
    posterPath = posterPath,
    releaseDate = releaseDate,
    overview = overview
)