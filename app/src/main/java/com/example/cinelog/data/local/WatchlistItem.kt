package com.example.cinelog.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * A movie saved inside one watchlist. The same movie can be saved in several lists
 * (each list gets its own row, so "watched" is tracked per list).
 * Deleting a list automatically deletes its items (CASCADE).
 */
@Entity(
    tableName = "watchlist_items",
    primaryKeys = ["watchlistId", "movieId"],
    foreignKeys = [
        ForeignKey(
            entity = Watchlist::class,
            parentColumns = ["id"],
            childColumns = ["watchlistId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("watchlistId")]
)
data class WatchlistItem(
    val watchlistId: Long,
    val movieId: Int,
    val title: String,
    val posterPath: String?,
    val releaseDate: String?,
    val overview: String?,
    val watched: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)

fun WatchlistItem.toMovie() = Movie(
    id = movieId,
    title = title,
    posterPath = posterPath,
    releaseDate = releaseDate,
    overview = overview,
    watched = watched
)

fun Movie.toItem(listId: Long) = WatchlistItem(
    watchlistId = listId,
    movieId = id,
    title = title,
    posterPath = posterPath,
    releaseDate = releaseDate,
    overview = overview,
    watched = watched
)
