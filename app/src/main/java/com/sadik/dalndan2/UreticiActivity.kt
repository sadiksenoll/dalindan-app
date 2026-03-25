package com.sadik.dalndan2

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.GridLayoutManager
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import java.util.Locale

class UreticiActivity : ComponentActivity() {
    private lateinit var productAdapter: ProductAdapter
    private lateinit var cityName: String
    private var cityImageRes: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_uretici)

        cityName = intent.getStringExtra("city_name") ?: ""
        cityImageRes = intent.getIntExtra("city_image_res", 0)
        val isProducerMode = intent.getBooleanExtra("is_producer", true)
        val allowCart = intent.getBooleanExtra("allow_cart", !isProducerMode)

        val cover = findViewById<ImageView>(R.id.imageCityCover)
        if (cityImageRes != 0) cover.setImageResource(cityImageRes)

        val shopName = if (cityName.isBlank()) "Mağaza" else "$cityName Peynir & Bal"
        findViewById<TextView>(R.id.textShopTitle).text = shopName
        findViewById<TextView>(R.id.textLocation).text =
            if (cityName.isBlank()) "Türkiye" else "$cityName, Türkiye"

        val cityReviews = WorkshopReviewRepository.getReviews(this, cityName)
        val averageRating = if (cityReviews.isEmpty()) 0.0
        else cityReviews.map { (it.packagingStars + it.productStars) / 2.0 }.average()
        findViewById<TextView>(R.id.textRating).text = if (cityReviews.isEmpty()) {
            "—"
        } else {
            String.format(Locale("tr", "TR"), "%.1f", averageRating)
        }
        findViewById<TextView>(R.id.textReviews).text = "${cityReviews.size} Değerlendirme"

        val btnViewWorkshop = findViewById<MaterialButton>(R.id.btnViewWorkshop)
        if (isProducerMode) {
            btnViewWorkshop.visibility = View.GONE
        } else {
            btnViewWorkshop.visibility = View.VISIBLE
            btnViewWorkshop.setOnClickListener {
                startActivity(
                    Intent(this, ProducerWorkshopActivity::class.java).apply {
                        putExtra("city_name", cityName)
                        putExtra("editable", false)
                    }
                )
            }
        }

        val recycler = findViewById<RecyclerView>(R.id.recyclerProducts)
        recycler.layoutManager = GridLayoutManager(this, 2)
        productAdapter = ProductAdapter(
            items = visibleProductsFor(isProducerMode),
            onAddToCartClick = { },
            isProducerMode = isProducerMode,
            onProducerOptionsClick = { position, item ->
                showProductOptionsDialog(position, item)
            },
            onItemClick = { item ->
                showProductDetailSheet(item, isProducerMode, allowCart)
            }
        )
        recycler.adapter = productAdapter

        val producerBar = findViewById<View>(R.id.producerBottomBar)

        if (isProducerMode) {
            producerBar.visibility = View.VISIBLE
            setRecyclerBottomToView(recycler, R.id.producerBottomBar)
        } else {
            producerBar.visibility = View.GONE
            setRecyclerBottomToParent(recycler)
        }

        // Producer bottom bar clicks
        findViewById<View>(R.id.navPanel).setOnClickListener {
            startActivity(
                Intent(this, ProducerPanelActivity::class.java).apply {
                    putExtra("city_name", cityName)
                    putExtra("city_image_res", cityImageRes)
                }
            )
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        findViewById<View>(R.id.navOrders).setOnClickListener {
            startActivity(
                Intent(this, ProducerOrdersActivity::class.java).apply {
                    putExtra("city_name", cityName)
                }
            )
        }
        findViewById<View>(R.id.navAddProduct).setOnClickListener {
            startActivity(
                Intent(this, AddProductActivity::class.java).apply {
                    putExtra("city_name", cityName)
                }
            )
        }
        // Mağazam → open customer preview mode
        findViewById<View>(R.id.navShop).setOnClickListener {
            startActivity(
                Intent(this, UreticiActivity::class.java).apply {
                    putExtra("city_name", cityName)
                    putExtra("city_image_res", cityImageRes)
                    putExtra("is_producer", false)
                    putExtra("allow_cart", false)
                }
            )
        }
        findViewById<View>(R.id.navProfile).setOnClickListener {
            startActivity(
                Intent(this, ProducerProfileActivity::class.java).apply {
                    putExtra("city_name", cityName)
                }
            )
        }

    }

    private fun setRecyclerBottomToView(recycler: RecyclerView, anchorId: Int) {
        val params = recycler.layoutParams as ConstraintLayout.LayoutParams
        params.bottomToTop = anchorId
        params.bottomToBottom = ConstraintLayout.LayoutParams.UNSET
        recycler.layoutParams = params
    }

    private fun setRecyclerBottomToParent(recycler: RecyclerView) {
        val params = recycler.layoutParams as ConstraintLayout.LayoutParams
        params.bottomToTop = ConstraintLayout.LayoutParams.UNSET
        params.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
        recycler.layoutParams = params
    }

    private fun showProductOptionsDialog(position: Int, item: ProductItem) {
        val dialogView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            val dp = resources.displayMetrics.density

            val header = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(
                    (20 * dp).toInt(), (20 * dp).toInt(),
                    (20 * dp).toInt(), (12 * dp).toInt()
                )
            }

            val titleView = TextView(context).apply {
                text = item.title
                textSize = 15f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                setTextColor(resources.getColor(R.color.earth_brown_900, null))
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            }

            val priceView = TextView(context).apply {
                text = item.priceText
                textSize = 13f
                setTextColor(resources.getColor(R.color.rustic_brown, null))
                setPadding(0, (4 * dp).toInt(), 0, 0)
            }

            header.addView(titleView)
            header.addView(priceView)
            addView(header)

            val divider = View(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (1 * dp).toInt()
                )
                setBackgroundColor(resources.getColor(R.color.earth_brown_100, null))
            }
            addView(divider)

            val deleteRow = TextView(context).apply {
                text = "🗑  Ürünü Sil"
                textSize = 15f
                setTextColor(Color.parseColor("#D32F2F"))
                setPadding(
                    (20 * dp).toInt(), (18 * dp).toInt(),
                    (20 * dp).toInt(), (18 * dp).toInt()
                )
                isClickable = true
                isFocusable = true
                background = android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(Color.parseColor("#22D32F2F")),
                    null, null
                )
            }
            addView(deleteRow)

            val divider2 = View(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (1 * dp).toInt()
                )
                setBackgroundColor(resources.getColor(R.color.earth_brown_100, null))
            }
            addView(divider2)

            val toggleLabel = if (item.isVisible) "⏸  Pasife Al" else "▶  Aktife Al"
            val toggleColor = if (item.isVisible)
                resources.getColor(R.color.earth_brown_700, null)
            else
                resources.getColor(R.color.rustic_brown, null)

            val toggleRow = TextView(context).apply {
                text = toggleLabel
                textSize = 15f
                setTextColor(toggleColor)
                setPadding(
                    (20 * dp).toInt(), (18 * dp).toInt(),
                    (20 * dp).toInt(), (18 * dp).toInt()
                )
                isClickable = true
                isFocusable = true
            }
            addView(toggleRow)

            val divider3 = View(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (1 * dp).toInt()
                )
                setBackgroundColor(resources.getColor(R.color.earth_brown_100, null))
            }
            addView(divider3)

            val cancelRow = TextView(context).apply {
                text = "İptal"
                textSize = 14f
                gravity = android.view.Gravity.CENTER
                setTextColor(resources.getColor(R.color.earth_brown_700, null))
                setPadding(
                    (20 * dp).toInt(), (14 * dp).toInt(),
                    (20 * dp).toInt(), (20 * dp).toInt()
                )
                isClickable = true
                isFocusable = true
            }
            addView(cancelRow)

            val dialog = AlertDialog.Builder(this@UreticiActivity)
                .setView(this)
                .create()
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.window?.setLayout(
                (280 * dp).toInt(),
                android.view.WindowManager.LayoutParams.WRAP_CONTENT
            )

            deleteRow.setOnClickListener {
                dialog.dismiss()
                AlertDialog.Builder(this@UreticiActivity)
                    .setTitle("Ürünü Sil")
                    .setMessage("\"${item.title}\" ürününü mağazandan kaldırmak istediğine emin misin?")
                    .setPositiveButton("Evet, Sil") { _, _ ->
                        ProductRepository.removeProduct(this@UreticiActivity, cityName, position)
                        productAdapter.updateItems(visibleProductsFor(true))
                        Toast.makeText(this@UreticiActivity, "Ürün silindi", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Vazgeç", null)
                    .show()
            }
            toggleRow.setOnClickListener {
                dialog.dismiss()
                val updated = item.copy(isVisible = !item.isVisible)
                ProductRepository.replaceProduct(this@UreticiActivity, cityName, position, updated)
                productAdapter.updateItems(visibleProductsFor(true))
                val msg = if (updated.isVisible) "Ürün aktife alındı" else "Ürün pasife alındı"
                Toast.makeText(this@UreticiActivity, msg, Toast.LENGTH_SHORT).show()
            }
            cancelRow.setOnClickListener { dialog.dismiss() }

            dialog.show()
        }
    }

    private fun showProductDetailSheet(item: ProductItem, producerMode: Boolean, allowCart: Boolean) {
        val sheet = BottomSheetDialog(this, R.style.BottomSheetDialogTheme)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_product_detail, null)

        val imageView = view.findViewById<ImageView>(R.id.detailImage)
        val uriStr = item.imageUri?.takeIf { it.isNotBlank() }
        if (uriStr != null) {
            imageView.setImageURI(Uri.parse(uriStr))
        } else {
            imageView.setImageResource(item.imageRes ?: R.drawable.trabzonn)
        }

        val displayTitle = if (producerMode) item.title else ProductTitleFormatter.forCustomer(item.title)
        view.findViewById<TextView>(R.id.detailTitle).text = displayTitle
        view.findViewById<TextView>(R.id.detailPrice).text = item.priceText

        val quantityInput = view.findViewById<TextInputEditText>(R.id.detailInputQuantity)
        val btnMinus = view.findViewById<MaterialButton>(R.id.detailBtnMinus)
        val btnPlus = view.findViewById<MaterialButton>(R.id.detailBtnPlus)
        val totalText = view.findViewById<TextView>(R.id.detailTotalPrice)

        fun parseUnitAndUnitPrice(priceText: String): Pair<String, Double?> {
            val parts = priceText.split("/")
            if (parts.size < 2) return "Adet" to null
            val unit = parts[1].trim()
            val left = parts[0]
            val rawNumber = left.replace("TL", "", ignoreCase = true)
                .replace("₺", "")
                .trim()
                .replace(",", ".")
            val price = rawNumber.toDoubleOrNull()
            return unit to price
        }

        val (unit, unitPrice) = parseUnitAndUnitPrice(item.priceText)
        view.findViewById<TextView>(R.id.detailQuantityLabel).text = "Miktar ($unit)"

        fun readQuantity(): Double {
            val raw = quantityInput.text?.toString()?.trim().orEmpty().replace(",", ".")
            val value = raw.toDoubleOrNull() ?: 1.0
            return if (value <= 0.0) 1.0 else value
        }

        fun renderTotal() {
            val q = readQuantity()
            if (unitPrice == null) {
                totalText.text = "—"
                return
            }
            val total = unitPrice * q
            val money = String.format(Locale("tr", "TR"), "%.2f ₺", total)
            totalText.text = money
        }

        btnMinus.setOnClickListener {
            val q = readQuantity()
            val step = if (unit.equals("Adet", ignoreCase = true)) 1.0 else 0.5
            val next = (q - step).coerceAtLeast(step)
            val text = if (next % 1.0 == 0.0) next.toInt().toString() else next.toString()
            quantityInput.setText(text)
            quantityInput.setSelection(text.length)
            renderTotal()
        }

        btnPlus.setOnClickListener {
            val q = readQuantity()
            val step = if (unit.equals("Adet", ignoreCase = true)) 1.0 else 0.5
            val next = q + step
            val text = if (next % 1.0 == 0.0) next.toInt().toString() else next.toString()
            quantityInput.setText(text)
            quantityInput.setSelection(text.length)
            renderTotal()
        }

        quantityInput.doAfterTextChanged {
            renderTotal()
        }

        renderTotal()

        val btnCart = view.findViewById<MaterialButton>(R.id.detailBtnAddToCart)
        if (producerMode || !allowCart) {
            btnCart.visibility = View.GONE
        } else {
            btnCart.visibility = View.VISIBLE
            btnCart.setOnClickListener {
                btnCart.isEnabled = false
                btnCart.text = "Ekleniyor..."

                val q = readQuantity()
                if (unitPrice == null) {
                    btnCart.isEnabled = true
                    btnCart.text = "Sepete Ekle"
                    Toast.makeText(this, "Fiyat okunamadı", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val newCartItem = CartItem(
                    title = displayTitle,
                    unit = unit,
                    quantity = q,
                    unitPrice = unitPrice,
                    imageUri = item.imageUri,
                    imageRes = item.imageRes,
                )

                when (
                    val result = CartRepository.tryAddItem(
                        context = this,
                        cityName = this@UreticiActivity.cityName,
                        newItem = newCartItem
                    )
                ) {
                    is CartRepository.AddToCartResult.Added -> {
                        sheet.dismiss()
                        Toast.makeText(this, "Sepete eklendi", Toast.LENGTH_SHORT).show()
                    }

                    is CartRepository.AddToCartResult.BlockedByCity -> {
                        btnCart.isEnabled = true
                        btnCart.text = "Sepete Ekle"

                        val locked = result.lockedCity
                        val current = this@UreticiActivity.cityName
                        MaterialAlertDialogBuilder(this)
                            .setTitle("Sepet sadece tek şehirden")
                            .setMessage(
                                "Sepetinde şu an $locked şehrinden ürünler var.\n\n$current şehrinden ürün eklemek için sepeti temizlemelisin."
                            )
                            .setNegativeButton("Vazgeç") { d, _ ->
                                d.dismiss()
                            }
                            .setPositiveButton("Sepeti Temizle") { d, _ ->
                                d.dismiss()
                                CartRepository.clear(this)
                                val retry = CartRepository.tryAddItem(
                                    context = this,
                                    cityName = this@UreticiActivity.cityName,
                                    newItem = newCartItem
                                )
                                if (retry is CartRepository.AddToCartResult.Added) {
                                    sheet.dismiss()
                                    Toast.makeText(this, "Sepet temizlendi ve ürün eklendi", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(this, "Ürün eklenemedi", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .show()
                    }
                }
            }
        }

        sheet.setContentView(view)
        sheet.show()
    }

    private val isProducerModeStored: Boolean
        get() = intent.getBooleanExtra("is_producer", true)

    private fun visibleProductsFor(producerMode: Boolean): List<ProductItem> {
        val all = ProductRepository.getProducts(this, cityName)
        return if (producerMode) all else all.filter { it.isVisible }
    }

    override fun onResume() {
        super.onResume()
        productAdapter.updateItems(visibleProductsFor(isProducerModeStored))
    }
}
