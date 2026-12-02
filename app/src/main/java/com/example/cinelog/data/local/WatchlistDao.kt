package com.example.cinelog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {

    // ---- lists ----
    @Query("SELECT * FROM watchlists ORDER BY createdAt ASC, id ASC")
    fun observeWatchlists(): Flow<List<Watchlist>>

    @Insert
    suspend fun insertWatchlist(watchlist: Watchlist): Long

    @Query("UPDATE watchlists SET name = :name WHERE id = :id")
    suspend fun renameWatchlist(id: Long, name: String)

    @Query("DELETE FROM watchlists WHERE id = :id")
    suspend fun deleteWatchlist(id: Long)

    // ---- items ----
    @Query("SELECT * FROM watchlist_items WHERE watchlistId = :listId ORDER BY addedAt DESC")
    fun observeItems(listId: Long): Flow<List<WatchlistItem>>

    /** Ids of every list that already contains this movie. */
    @Query("SELECT watchlistId FROM watchlist_items WHERE movieId = :movieId")
    fun observeListIdsContaining(movieId: Int): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItem(item: WatchlistItem)

    @Query("DELETE FROM watchlist_items WHERE watchlistId = :listId AND movieId = :movieId")
    suspend fun removeItem(listId: Long, movieId: Int)

    @Query("UPDATE watchlist_items SET watched = :watched WHERE watchlistId = :listId AND movieId = :movieId")
    suspend fun setWatched(listId: Long, movieId: Int, watched: Boolean)
}
