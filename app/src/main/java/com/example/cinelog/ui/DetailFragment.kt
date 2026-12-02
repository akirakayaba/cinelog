package com.example.cinelog.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.cinelog.R
import com.example.cinelog.data.local.Movie
import com.example.cinelog.data.remote.RetrofitClient
import com.example.cinelog.databinding.FragmentDetailBinding

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var vm: WatchlistViewModel
    private lateinit var movie: Movie
    private var contextListId = -1L                 // the list this screen was opened from (-1 = none)
    private var savedListIds: Set<Long> = emptySet() // lists that already contain this movie

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        vm = ViewModelProvider(requireActivity())[WatchlistViewModel::class.java]

        val args = requireArguments()
        movie = Movie(
            id = args.getInt("id"),
            title = args.getString("title") ?: "",
            posterPath = args.getString("posterPath"),
            releaseDate = args.getString("releaseDate"),
            overview = args.getString("overview")
        )
        contextListId = args.getLong("listId", -1L)

        binding.title.text = movie.title
        binding.releaseDate.text = "RELEASED: ${movie.releaseDate?.ifBlank { null } ?: "UNKNOWN"}"
        binding.overview.text = movie.overview?.ifBlank { null } ?: "No description available."
        movie.posterPath?.let {
            Glide.with(this).load(RetrofitClient.IMAGE_BASE_URL + it).into(binding.poster)
        }

        binding.btnBack.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        // Heart button: shows whether the movie is saved anywhere, opens the list picker
        vm.listIdsContaining(movie.id).observe(viewLifecycleOwner) { ids ->
            savedListIds = ids.toSet()
            val saved = ids.isNotEmpty()
            binding.btnWatchlist.text = if (saved) "♥ SAVED · EDIT LISTS" else "♥ ADD TO WATCHLIST"
            binding.btnWatchlist.setBackgroundResource(
                if (saved) R.drawable.bg_button_pink else R.drawable.bg_button_yellow
            )
        }

        binding.btnWatchlist.setOnClickListener {
            Dialogs.pickLists(
                requireContext(),
                "SAVE TO...",
                vm.watchlists.value.orEmpty(),
                savedListIds,
                onToggle = { list, checked ->
                    if (checked) vm.addToList(list.id, movie)
                    else vm.removeFromList(list.id, movie.id)
                },
                onNewList = {
                    Dialogs.askName(requireContext(), "NEW WATCHLIST", confirm = "CREATE") { name ->
                        vm.createListAndAdd(name, movie)
                    }
                }
            )
        }

        // Watched button: only when opened from inside a list that contains this movie
        if (contextListId != -1L) {
            vm.items(contextListId).observe(viewLifecycleOwner) { items ->
                val item = items.firstOrNull { it.id == movie.id }
                if (item == null) {
                    binding.btnWatched.visibility = View.GONE
                } else {
                    binding.btnWatched.visibility = View.VISIBLE
                    binding.btnWatched.text =
                        if (item.watched) "↺ MARK AS UNWATCHED" else "✓ MARK AS WATCHED"
                    binding.btnWatched.setBackgroundResource(
                        if (item.watched) R.drawable.bg_button_pink else R.drawable.bg_button_cyan
                    )
                    binding.btnWatched.setOnClickListener {
                        vm.setWatched(contextListId, movie.id, !item.watched)
                    }
                }
            }
        }

        binding.castHeader.setOnClickListener {
            val open = binding.castContent.visibility == View.VISIBLE
            binding.castContent.visibility = if (open) View.GONE else View.VISIBLE
            binding.castHeader.text = if (open) "CAST DETAILS ▼" else "CAST DETAILS ▲"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(movie: Movie, listId: Long = -1L) = DetailFragment().apply {
            arguments = bundleOf(
                "id" to movie.id,
                "title" to movie.title,
                "posterPath" to movie.posterPath,
                "releaseDate" to movie.releaseDate,
                "overview" to movie.overview,
                "listId" to listId
            )
        }
    }
}
