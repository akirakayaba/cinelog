package com.example.cinelog.data.local

data class Movie(
    val id :Int,
    val title : String,
    val posterPath : String? = null,
    val releaseDate: String? = null,
    val overview: String? = null,
    val watched: Boolean = false,
    val rating: Float? = null
)