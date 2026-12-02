package com.example.cinelog.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One named list, e.g. "Weekend Movies".
 * `type` is ready for later: "MOVIE" now, "ANIME" / "MANGA" when you add them.
 */
@Entity(tableName = "watchlists")
data class Watchlist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String = "MOVIE",
    val createdAt: Long = System.currentTimeMillis()
)
