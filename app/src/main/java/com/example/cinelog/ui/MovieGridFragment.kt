package com.example.cinelog.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cinelog.R
import com.example.cinelog.data.local.Movie
import com.example.cinelog.databinding.FragmentMovieGridBinding

/** TRENDING / BROWSE / LATEST tabs (TMDB). The WATCHLIST tab is WatchlistHostFragment now. */
class MovieGridFragment : Fragment() {

    private var _binding: FragmentMovieGridBinding? = null
    private val binding get() = _binding!!

    private val viewModel by lazy { ViewModelProvider(this)[MovieViewModel::class.java] }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovieGridBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val mode = requireArguments().getString(ARG_MODE) ?: "TRENDING"
        binding.screenTitle.text = mode
        binding.searchInput.visibility = if (mode == "BROWSE") View.VISIBLE else View.GONE

        val adapter = MovieAdapter(onClick = { movie -> openDetail(movie) })
        val gridLayout = GridLayoutManager(requireContext(), 3)
        binding.recycler.layoutManager = gridLayout
        binding.recycler.adapter = adapter

        // Load the next page when the user scrolls near the bottom
        binding.recycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val lastVisible = gridLayout.findLastVisibleItemPosition()
                if (lastVisible >= gridLayout.itemCount - 6) {
                    viewModel.loadNextPage()
                }
            }
        })

        viewModel.movies.observe(viewLifecycleOwner) { adapter.submitList(it) }

        viewModel.loading.observe(viewLifecycleOwner) { loading ->
            binding.loadingText.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            binding.errorText.visibility = if (message != null) View.VISIBLE else View.GONE
            binding.errorText.text = message
        }

        binding.errorText.setOnClickListener { viewModel.load(mode, force = true) }

        binding.searchInput.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.search(v.text.toString())
                true
            } else false
        }

        viewModel.load(mode)
    }

    private fun openDetail(movie: Movie) {
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, DetailFragment.newInstance(movie))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_MODE = "mode"
        fun newInstance(mode: String) = MovieGridFragment().apply {
            arguments = bundleOf(ARG_MODE to mode)
        }
    }
}
