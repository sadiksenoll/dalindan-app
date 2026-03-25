package com.sadik.dalndan2

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

data class ProductItem(
    val title: String,
    val priceText: String,
    @DrawableRes val imageRes: Int? = null,
    val imageUri: String? = null,
    val isVisible: Boolean = true,
    val categoryId: String = "",
    val categoryTitle: String = "",
)

class ProductAdapter(
    private var items: List<ProductItem>,
    private val onAddToCartClick: (ProductItem) -> Unit,
    private val isProducerMode: Boolean = false,
    private val onProducerOptionsClick: ((position: Int, item: ProductItem) -> Unit)? = null,
    private val onItemClick: ((item: ProductItem) -> Unit)? = null,
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    fun updateItems(newItems: List<ProductItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view, onAddToCartClick, isProducerMode, onProducerOptionsClick, onItemClick)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    override fun getItemCount(): Int = items.size

    class ProductViewHolder(
        itemView: View,
        private val onAddToCartClick: (ProductItem) -> Unit,
        private val isProducerMode: Boolean,
        private val onProducerOptionsClick: ((position: Int, item: ProductItem) -> Unit)?,
        private val onItemClick: ((item: ProductItem) -> Unit)?,
    ) : RecyclerView.ViewHolder(itemView) {

        private val image: ImageView = itemView.findViewById(R.id.imageProduct)
        private val title: TextView = itemView.findViewById(R.id.textProductTitle)
        private val price: TextView = itemView.findViewById(R.id.textProductPrice)
        private val btnAdd: MaterialButton = itemView.findViewById(R.id.btnAddToCart)
        private val btnOptions: MaterialButton = itemView.findViewById(R.id.btnProducerOptions)
        private val pasifBadge: TextView = itemView.findViewById(R.id.textPasifBadge)

        fun bind(item: ProductItem, position: Int) {
            val imageUri = item.imageUri?.takeIf { it.isNotBlank() }
            if (imageUri != null) {
                image.setImageURI(Uri.parse(imageUri))
            } else {
                image.setImageResource(item.imageRes ?: R.drawable.trabzonn)
            }
            title.text = if (isProducerMode) item.title else ProductTitleFormatter.forCustomer(item.title)
            price.text = item.priceText

            // Cart FAB is always hidden on the card — cart is added from detail screen
            btnAdd.visibility = View.GONE

            if (isProducerMode) {
                btnOptions.visibility = View.VISIBLE
                btnOptions.setOnClickListener {
                    onProducerOptionsClick?.invoke(position, item)
                }
                // Dim inactive products for producer
                itemView.alpha = if (item.isVisible) 1f else 0.55f
                pasifBadge.visibility = if (item.isVisible) View.GONE else View.VISIBLE
            } else {
                btnOptions.visibility = View.GONE
                itemView.alpha = 1f
                pasifBadge.visibility = View.GONE
            }

            itemView.setOnClickListener { onItemClick?.invoke(item) }
        }
    }
}
