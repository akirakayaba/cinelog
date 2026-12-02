package com.example.cinelog.ui

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cinelog.data.MoviePage
import com.example.cinelog.data.MovieRepository
import com.example.cinelog.data.local.Movie
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MovieViewModel(
    private val repository: MovieRepository = MovieRepository()
) : ViewModel() {

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> = _movies

    private val _loading = MutableLiveData(false)   // true only for the first page
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var source: (suspend (Int) -> MoviePage)? = null
    private var loadedKey: String? = null
    private var currentPage = 0
    private var totalPages = 1
    private var isFetching = false
    private var generation = 0          // changes whenever we start a new list
    private var job: Job? = null
    private val all = mutableListOf<Movie>()

    fun load(mode: String, force: Boolean = false) {
        if (!force && loadedKey == mode && _movies.value != null) return
        loadedKey = mode
        startNew { page ->
            when (mode) {
                "TRENDING" -> repository.getTrending(page)
                "LATEST" -> repository.getNowPlaying(page)
                else -> repository.getPopular(page)   // BROWSE
            }
        }
    }

    fun search(query: String) {
        if (query.isBlank()) {
            load("BROWSE", force = true)
        } else {
            loadedKey = "SEARCH:$query"
            startNew { page -> repository.searchMovies(query.trim(), page) }
        }
    }

    fun loadNextPage() = fetchNext()

    private fun startNew(newSource: suspend (Int) -> MoviePage) {
        job?.cancel()
        generation++
        isFetching = false
        source = newSource
        currentPage = 0
        totalPages = 1
        all.clear()
        _movies.value = emptyList()
        fetchNext()
    }

    private fun fetchNext() {
        val src = source ?: return
        if (isFetching || currentPage >= totalPages) return

        isFetching = true
        val gen = generation
        val pageToLoad = currentPage + 1

        job = viewModelScope.launch {
            if (pageToLoad == 1) {
                _loading.value = true
                _error.value = null
            }
            try {
                val result = src(pageToLoad)
                if (gen != generation) return@launch   // a newer search replaced this one
                currentPage = result.page
                totalPages = minOf(result.totalPages, 500)   // TMDB's page limit
                all.addAll(result.movies)
                _movies.value = all.distinctBy { it.id }     // lists can repeat a movie across pages
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("CineLog", "Load failed (page $pageToLoad)", e)
                if (gen == generation && pageToLoad == 1) {
                    _error.value = "COULDN'T LOAD MOVIES.\nTAP TO RETRY."
                }
                // a failed later page just retries on the next scroll
            } finally {
                if (gen == generation) {
                    isFetching = false
                    if (pageToLoad == 1) _loading.value = false
                }
            }
        }
    }
}