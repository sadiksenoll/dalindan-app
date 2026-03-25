package com.sadik.dalndan2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.recyclerview.widget.RecyclerView

data class UreticiItem(
    val name: String,
    val tagline: String,
    val ratingText: String,
    @DrawableRes val imageRes: Int,
)

class UreticiAdapter(
    private val items: List<UreticiItem>,
    private val onItemClick: (UreticiItem) -> Unit,
) : RecyclerView.Adapter<UreticiAdapter.UreticiViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UreticiViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_uretici, parent, false)
        return UreticiViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: UreticiViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class UreticiViewHolder(
        itemView: View,
        private val onItemClick: (UreticiItem) -> Unit,
    ) : RecyclerView.ViewHolder(itemView) {

        private val image: ImageView = itemView.findViewById(R.id.imageProducer)
        private val cityBadge: TextView = itemView.findViewById(R.id.textCityBadge)
        private val name: TextView = itemView.findViewById(R.id.textProducerName)
        private val tagline: TextView = itemView.findViewById(R.id.textProducerTagline)
        private val rating: TextView = itemView.findViewById(R.id.textProducerRating)

        fun bind(item: UreticiItem) {
            val city = item.name.removeSuffix(" Mağazası")
            image.setImageResource(item.imageRes)
            cityBadge.text = city
            name.text = item.name
            tagline.text = item.tagline
            rating.text = item.ratingText

            itemView.setOnClickListener {
                onItemClick(item)
            }
        }
    }
}
