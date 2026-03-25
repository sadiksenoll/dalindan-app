package com.sadik.dalndan2

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import java.util.Locale

class SepetimActivity : ComponentActivity() {

    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sepetim)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        val recycler = findViewById<RecyclerView>(R.id.recyclerCart)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = CartAdapter(emptyList())
        recycler.adapter = adapter

        findViewById<MaterialButton>(R.id.btnClearCart).setOnClickListener {
            CartRepository.clear(this)
            render()
            Toast.makeText(this, "Sepet temizlendi", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnCheckout).setOnClickListener {
            if (CartRepository.getItems(this).isEmpty()) {
                Toast.makeText(this, "Sepetin boş", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            startActivity(android.content.Intent(this, CheckoutActivity::class.java))
        }

        render()
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val items = CartRepository.getItems(this)
        adapter.update(items)

        val emptyText = findViewById<TextView>(R.id.textEmpty)
        emptyText.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE

        val total = items.sumOf { it.unitPrice * it.quantity }
        val money = String.format(Locale("tr", "TR"), "%.2f ₺", total)
        findViewById<TextView>(R.id.textCartTotal).text = money
    }
}

private class CartAdapter(
    private var items: List<CartItem>
) : RecyclerView.Adapter<CartAdapter.VH>() {

    fun update(newItems: List<CartItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): VH {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class VH(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        private val image: ImageView = itemView.findViewById(R.id.imageCart)
        private val title: TextView = itemView.findViewById(R.id.textCartTitle)
        private val meta: TextView = itemView.findViewById(R.id.textCartMeta)
        private val lineTotal: TextView = itemView.findViewById(R.id.textCartLineTotal)
        private val unitPrice: TextView = itemView.findViewById(R.id.textCartUnitPrice)

        fun bind(item: CartItem) {
            val imageUri = item.imageUri?.takeIf { it.isNotBlank() }
            if (imageUri != null) {
                image.setImageURI(Uri.parse(imageUri))
            } else {
                image.setImageResource(item.imageRes ?: R.drawable.trabzonn)
            }

            title.text = ProductTitleFormatter.forCustomer(item.title)

            val qtyText = if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString()
            meta.text = "$qtyText ${item.unit}"

            val line = item.unitPrice * item.quantity
            lineTotal.text = String.format(Locale("tr", "TR"), "%.2f ₺", line)
            unitPrice.text = String.format(Locale("tr", "TR"), "%.2f ₺ / %s", item.unitPrice, item.unit)
        }
    }
}
