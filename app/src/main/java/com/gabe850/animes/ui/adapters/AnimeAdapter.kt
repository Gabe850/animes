package com.gabe850.animes.ui.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.gabe850.animes.databinding.ItemAnimeBinding
import com.gabe850.core.models.Anime

class AnimeAdapter(
    private val onClick: (Anime) -> Unit
) : ListAdapter<Anime, AnimeAdapter.ViewHolder>(Diff) {

    class ViewHolder(val binding: ItemAnimeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        ItemAnimeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val anime = getItem(position)
        val b = holder.binding

        b.title.text = anime.displayTitle

        val score = anime.averageScore
        b.score.isVisible = score != null
        if (score != null) b.score.text = "★ %.1f".format(score / 10.0)

        // Enquanto a capa carrega, mostra a cor principal dela (o AniList manda isso)
        b.cover.setBackgroundColor(parseColor(anime.coverImage?.color))
        Glide.with(b.cover)
            .load(anime.coverImage?.large)
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(b.cover)

        b.root.setOnClickListener { onClick(anime) }
    }

    private fun parseColor(hex: String?): Int =
        runCatching { Color.parseColor(hex) }.getOrDefault(Color.DKGRAY)

    private object Diff : DiffUtil.ItemCallback<Anime>() {
        override fun areItemsTheSame(old: Anime, new: Anime) = old.id == new.id
        override fun areContentsTheSame(old: Anime, new: Anime) = old == new
    }
}
