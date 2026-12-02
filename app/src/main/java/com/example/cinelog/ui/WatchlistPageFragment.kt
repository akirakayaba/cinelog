package com.example.cinelog.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.example.cinelog.R
import com.example.cinelog.data.local.Movie
import com.example.cinelog.databinding.FragmentWatchlistPageBinding

/** The movie grid for ONE watchlist (one page of the swipe view). */
class WatchlistPageFragment : Fragment() {

    private var _binding: FragmentWatchlistPageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWatchlistPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val listId = requireArguments().getLong(ARG_LIST_ID)
        val vm = ViewModelProvider(requireActivity())[WatchlistViewModel::class.java]

        val adapter = MovieAdapter(
            onClick = { movie -> openDetail(movie, listId) },
            onLongClick = { movie ->
                Dialogs.confirm(
                    requireContext(),
                    "REMOVE?",
                    "Remove \"${movie.title}\" from this list?",
                    "REMOVE"
                ) { vm.removeFromList(listId, movie.id) }
            }
        )
        binding.recycler.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.recycler.adapter = adapter

        vm.items(listId).observe(viewLifecycleOwner) { movies ->
            adapter.submitList(movies)
            binding.emptyText.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun openDetail(movie: Movie, listId: Long) {
        // This fragment lives inside the pager, so use the ACTIVITY's fragment manager
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, DetailFragment.newInstance(movie, listId))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_LIST_ID = "listId"
        fun newInstance(listId: Long) = WatchlistPageFragment().apply {
            arguments = bundleOf(ARG_LIST_ID to listId)
        }
    }
}
