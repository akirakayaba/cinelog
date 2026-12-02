package com.example.cinelog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.cinelog.data.WatchlistRepository
import com.example.cinelog.data.local.AppDatabase
import com.example.cinelog.data.local.Movie
import com.example.cinelog.data.local.Watchlist
import kotlinx.coroutines.launch

/** Shared by the whole activity so every screen sees the same lists. */
class WatchlistViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = WatchlistRepository(AppDatabase.getInstance(application).watchlistDao())

    val watchlists: LiveData<List<Watchlist>> = repo.watchlists.asLiveData()

    fun items(listId: Long): LiveData<List<Movie>> = repo.items(listId).asLiveData()

    fun listIdsContaining(movieId: Int): LiveData<List<Long>> =
        repo.listIdsContaining(movieId).asLiveData()

    fun createList(name: String) {
        viewModelScope.launch { repo.createList(name) }
    }

    fun createListAndAdd(name: String, movie: Movie) {
        viewModelScope.launch {
            val id = repo.createList(name)
            repo.addToList(id, movie)
        }
    }

    fun renameList(id: Long, name: String) {
        viewModelScope.launch { repo.renameList(id, name) }
    }

    fun deleteList(id: Long) {
        viewModelScope.launch { repo.deleteList(id) }
    }

    fun addToList(listId: Long, movie: Movie) {
        viewModelScope.launch { repo.addToList(listId, movie) }
    }

    fun removeFromList(listId: Long, movieId: Int) {
        viewModelScope.launch { repo.removeFromList(listId, movieId) }
    }

    fun setWatched(listId: Long, movieId: Int, watched: Boolean) {
        viewModelScope.launch { repo.setWatched(listId, movieId, watched) }
    }
}
