package com.example.cinelog.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.cinelog.data.local.Movie
import com.example.cinelog.data.remote.RetrofitClient
import com.example.cinelog.databinding.ItemMovieBinding

class MovieAdapter(
    private val onClick: (Movie) -> Unit,
    private val onLongClick: ((Movie) -> Unit)? = null
) : ListAdapter<Movie, MovieAdapter.VH>(Diff) {

    class VH(val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val movie = getItem(position)
        holder.binding.title.text = movie.title
        holder.binding.badge.visibility = if (movie.watched) View.VISIBLE else View.GONE

        val url: String? = movie.posterPath?.let { RetrofitClient.IMAGE_BASE_URL + it }
        Glide.with(holder.binding.poster).load(url).into(holder.binding.poster)

        holder.binding.root.setOnClickListener { onClick(movie) }
        holder.binding.root.setOnLongClickListener {
            onLongClick?.invoke(movie)
            onLongClick != null
        }
    }

    object Diff : DiffUtil.ItemCallback<Movie>() {
        override fun areItemsTheSame(a: Movie, b: Movie) = a.id == b.id
        override fun areContentsTheSame(a: Movie, b: Movie) = a == b
    }
}
