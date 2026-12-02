package com.example.cinelog.data

import com.example.cinelog.data.local.Movie
import com.example.cinelog.data.local.Watchlist
import com.example.cinelog.data.local.WatchlistDao
import com.example.cinelog.data.local.toItem
import com.example.cinelog.data.local.toMovie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Everything about saved lists (Room). Network stuff stays in MovieRepository. */
class WatchlistRepository(private val dao: WatchlistDao) {

    val watchlists: Flow<List<Watchlist>> = dao.observeWatchlists()

    fun items(listId: Long): Flow<List<Movie>> =
        dao.observeItems(listId).map { rows -> rows.map { it.toMovie() } }

    fun listIdsContaining(movieId: Int): Flow<List<Long>> = dao.observeListIdsContaining(movieId)

    suspend fun createList(name: String): Long = dao.insertWatchlist(Watchlist(name = name))
    suspend fun renameList(id: Long, name: String) = dao.renameWatchlist(id, name)
    suspend fun deleteList(id: Long) = dao.deleteWatchlist(id)

    suspend fun addToList(listId: Long, movie: Movie) = dao.insertItem(movie.toItem(listId))
    suspend fun removeFromList(listId: Long, movieId: Int) = dao.removeItem(listId, movieId)
    suspend fun setWatched(listId: Long, movieId: Int, watched: Boolean) =
        dao.setWatched(listId, movieId, watched)
}
