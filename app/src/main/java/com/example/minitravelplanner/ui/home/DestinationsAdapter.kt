// ui/home/DestinationsAdapter.kt
package com.example.minitravelplanner.ui.home

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.minitravelplanner.R
import com.google.android.material.color.MaterialColors

class DestinationsAdapter(
    private val onItemClick: (DestinationUi) -> Unit,
    private val onFavoriteClick: (DestinationUi) -> Unit
) : ListAdapter<DestinationUi, DestinationsAdapter.DestinationVH>(Diff) {

    object Diff : DiffUtil.ItemCallback<DestinationUi>() {
        override fun areItemsTheSame(old: DestinationUi, new: DestinationUi) = old.id == new.id
        override fun areContentsTheSame(old: DestinationUi, new: DestinationUi) = old == new
    }

    inner class DestinationVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.homeDestinationNameTV)
        private val tvCountry: TextView = itemView.findViewById(R.id.homeDestinationCountryTV)
        private val tvPrice: TextView? = itemView.findViewById(R.id.homeDestinationPriceTV)
        private val favBtn: Button = itemView.findViewById(R.id.homeFavButton)

        fun bind(item: DestinationUi) {
            tvName.text = item.name
            tvCountry.text = item.country
            tvPrice?.apply {
                visibility = if (item.priceText.isNullOrBlank()) View.GONE else View.VISIBLE
                text = item.priceText
            }

            // Style the Favourite button based on isSaved
            styleFavorite(favBtn, item.isSaved)

            // Clicks
            itemView.setOnClickListener { onItemClick(item) }
            favBtn.setOnClickListener { onFavoriteClick(item) }
        }

        private fun styleFavorite(button: Button, isSaved: Boolean) {
            val ctx = button.context
            if (isSaved) {
                button.text = "Saved!"
                button.background = AppCompatResources.getDrawable(ctx, R.drawable.bg_fav_saved)
                button.setTextColor(ContextCompat.getColor(ctx, android.R.color.white))
            } else {
                button.text = "Favourite"
                button.background = AppCompatResources.getDrawable(ctx, R.drawable.bg_fav_default)
                // Use themed primary for text so it looks clickable
                val primary = MaterialColors.getColor(button, com.google.android.material.R.attr.colorPrimary)
                button.setTextColor(primary)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DestinationVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.destination_item, parent, false)
        return DestinationVH(view)
    }

    override fun onBindViewHolder(holder: DestinationVH, position: Int) {
        holder.bind(getItem(position))
    }

    override fun getItemId(position: Int): Long = getItem(position).id.hashCode().toLong()

    init {
        setHasStableIds(true)
    }
}
