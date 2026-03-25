package com.sadik.dalndan2

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.graphics.drawable.GradientDrawable
import android.widget.HorizontalScrollView
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.annotation.DrawableRes
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.setPadding
import androidx.core.view.ViewCompat
import com.sadik.dalndan2.ui.categories.CategoriesRoute
import com.sadik.dalndan2.ui.orders.OrdersRoute
import com.sadik.dalndan2.ui.profile.ProfileRoute
import com.sadik.dalndan2.ui.theme.Dalından2Theme

class MusteriActivity : ComponentActivity() {
    
    private var selectedNavItem: View? = null

    private var contentContainerMargins: IntArray? = null
    private var contentContainerDefaultHeight: Int? = null
    private var contentContainerDefaultWeight: Float? = null

    private data class CityUi(
        val viewId: Int,
        val cityName: String,
        @DrawableRes val imageRes: Int
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_musteri)

        cacheContentContainerDefaults()
        
        setupSearchButton()
        setupBottomNavigation()
        setupCityClicks()
    }

    private fun cacheContentContainerDefaults() {
        val container = findViewById<FrameLayout>(R.id.contentContainer)
        val params = container.layoutParams as? LinearLayout.LayoutParams ?: return
        contentContainerMargins = intArrayOf(
            params.leftMargin,
            params.topMargin,
            params.rightMargin,
            params.bottomMargin
        )

        contentContainerDefaultHeight = params.height
        contentContainerDefaultWeight = params.weight
    }

    private fun restoreContentContainerDefaults(container: FrameLayout) {
        val params = container.layoutParams as? LinearLayout.LayoutParams ?: return
        val defaultHeight = contentContainerDefaultHeight
        val defaultWeight = contentContainerDefaultWeight
        if (defaultHeight != null) params.height = defaultHeight
        if (defaultWeight != null) params.weight = defaultWeight
        container.layoutParams = params
    }
    
    
    private fun setupSearchButton() {
        val btnSearch = findViewById<View>(R.id.btnSearch)
        
        btnSearch.setOnClickListener {
            it.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(100)
                .withEndAction {
                    it.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(100)
                        .start()
                }
                .start()
            
            Toast.makeText(this, "Arama açılıyor...", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setupBottomNavigation() {
        val navKesfet = findViewById<View>(R.id.navKesfet)
        val navKategori = findViewById<View>(R.id.navKategori)
        val navSepetim = findViewById<View>(R.id.navSepetim)
        val navSiparisler = findViewById<View>(R.id.navSiparisler)
        val navProfil = findViewById<View>(R.id.navProfil)
        
        navKesfet.setOnClickListener {
            onNavItemClicked(it, "Keşfet")
            showKesfetContent()
        }
        
        navKategori.setOnClickListener {
            onNavItemClicked(it, "Kategori")
            showCategoriesInContainer()
        }
        
        navSepetim.setOnClickListener {
            onNavItemClicked(it, "Sepetim")
            startActivity(Intent(this, SepetimActivity::class.java))
        }
        
        navSiparisler.setOnClickListener {
            onNavItemClicked(it, "Siparişler")
            showOrdersInContainer()
        }
        
        navProfil.setOnClickListener {
            onNavItemClicked(it, "Profil")
            showProfileInContainer(focusOrders = false)
        }
        
        selectNavItem(navKesfet)
        showKesfetContent()
    }

    private fun setupCityClicks() {
        val cities = listOf(
            CityUi(R.id.cityTrabzon, "Trabzon", R.drawable.trabzonn),
            CityUi(R.id.cityKars, "Kars", R.drawable.karss),
            CityUi(R.id.cityAydin, "Aydın", R.drawable.aydnn),
            CityUi(R.id.cityOsmaniye, "Osmaniye", R.drawable.osmm),
            CityUi(R.id.cityHatay, "Hatay", R.drawable.hatayy),
        )

        cities.forEach { city ->
            findViewById<View>(city.viewId).setOnClickListener {
                showCityGallery(selectedImageRes = city.imageRes)
            }
        }
    }

    private fun showCityGallery(@DrawableRes selectedImageRes: Int) {
        val header = findViewById<View>(R.id.headerSection)
        header.visibility = View.VISIBLE

        val container = findViewById<FrameLayout>(R.id.contentContainer)
        container.visibility = View.VISIBLE
        container.removeAllViews()
        container.setPadding(dpToPx(12))

        val params = container.layoutParams as? LinearLayout.LayoutParams
        val margins = contentContainerMargins
        if (params != null && margins != null && margins.size == 4) {
            params.setMargins(margins[0], margins[1], margins[2], margins[3])
            params.height = dpToPx(240)
            params.weight = 0f
            container.layoutParams = params
        }

        container.setBackgroundColor(Color.TRANSPARENT)

        val cities = listOf(
            CityUi(R.id.cityTrabzon, "Trabzon", R.drawable.trabzonn),
            CityUi(R.id.cityKars, "Kars", R.drawable.karss),
            CityUi(R.id.cityAydin, "Aydın", R.drawable.aydnn),
            CityUi(R.id.cityOsmaniye, "Osmaniye", R.drawable.osmm),
            CityUi(R.id.cityHatay, "Hatay", R.drawable.hatayy),
        )

        val scrollView = HorizontalScrollView(this)
        scrollView.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        scrollView.isHorizontalScrollBarEnabled = false

        val row = LinearLayout(this)
        row.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        row.orientation = LinearLayout.HORIZONTAL
        row.setPadding(0)

        scrollView.addView(row)
        container.addView(scrollView)

        val cardHeight = ViewGroup.LayoutParams.MATCH_PARENT
        val cardWidth = dpToPx(320)

        var selectedIndex = 0
        cities.forEachIndexed { index, city ->
            if (city.imageRes == selectedImageRes) selectedIndex = index

            val card = FrameLayout(this)
            val cardParams = LinearLayout.LayoutParams(cardWidth, cardHeight)
            cardParams.marginEnd = dpToPx(12)
            card.layoutParams = cardParams

            val bg = GradientDrawable()
            bg.shape = GradientDrawable.RECTANGLE
            bg.cornerRadius = dpToPx(18).toFloat()
            bg.setColor(android.graphics.Color.BLACK)
            card.background = bg
            card.clipToOutline = true
            ViewCompat.setElevation(card, dpToPx(6).toFloat())

            val backgroundImage = ImageView(this)
            backgroundImage.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            backgroundImage.scaleType = ImageView.ScaleType.CENTER_CROP
            backgroundImage.alpha = 0.9f
            backgroundImage.setImageResource(city.imageRes)

            val foregroundImage = ImageView(this)
            foregroundImage.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            foregroundImage.adjustViewBounds = true
            foregroundImage.scaleType = ImageView.ScaleType.FIT_CENTER
            foregroundImage.setImageResource(city.imageRes)

            val ctaButton = TextView(this)
            val ctaBg = GradientDrawable()
            ctaBg.shape = GradientDrawable.RECTANGLE
            ctaBg.cornerRadius = dpToPx(999).toFloat()
            ctaBg.setColor(Color.parseColor("#EFFFFFFF"))
            ctaBg.setStroke(dpToPx(1), Color.parseColor("#33FFFFFF"))
            ctaButton.background = ctaBg
            ctaButton.text = "Dükkana Git"
            ctaButton.setTextColor(Color.parseColor("#111111"))
            ctaButton.setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
            ctaButton.textSize = 12.5f
            ctaButton.gravity = Gravity.CENTER
            ctaButton.setTypeface(null, Typeface.BOLD)
            ViewCompat.setElevation(ctaButton, dpToPx(6).toFloat())

            val ctaParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            ctaParams.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ctaParams.bottomMargin = dpToPx(12)
            ctaButton.layoutParams = ctaParams

            val openShop: (View) -> Unit = {
                openCityShop(city)
            }
            card.setOnClickListener(openShop)
            backgroundImage.setOnClickListener(openShop)
            foregroundImage.setOnClickListener(openShop)
            ctaButton.setOnClickListener(openShop)

            card.addView(backgroundImage)
            card.addView(foregroundImage)
            card.addView(ctaButton)
            row.addView(card)
        }

        scrollView.post {
            val child = row.getChildAt(selectedIndex)
            if (child != null) scrollView.smoothScrollTo(child.left, 0)
        }
    }

    private fun showKesfetContent() {
        val header = findViewById<View>(R.id.headerSection)
        header.visibility = View.VISIBLE

        val container = findViewById<FrameLayout>(R.id.contentContainer)

        val randomImages = listOf(
            R.drawable.trabzonn,
            R.drawable.karss,
            R.drawable.aydnn,
            R.drawable.osmm,
            R.drawable.hatayy,
        )

        val randomRes = randomImages.random()
        showCityGallery(selectedImageRes = randomRes)
    }

    private fun openCityShop(city: CityUi) {
        val intent = Intent(this, UreticiActivity::class.java)
        intent.putExtra("city_name", city.cityName)
        intent.putExtra("city_image_res", city.imageRes)
        intent.putExtra("is_producer", false)
        startActivity(intent)
    }

    private fun showCategoriesInContainer() {
        val header = findViewById<View>(R.id.headerSection)
        header.visibility = View.GONE

        val container = findViewById<FrameLayout>(R.id.contentContainer)
        container.visibility = View.VISIBLE
        container.removeAllViews()
        restoreContentContainerDefaults(container)

        val params = container.layoutParams as? LinearLayout.LayoutParams
        if (params != null) {
            params.setMargins(0, 0, 0, 0)
            container.layoutParams = params
        }

        container.setBackgroundColor(Color.WHITE)

        val composeView = ComposeView(this)
        composeView.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        composeView.setContent {
            Dalından2Theme {
                CategoriesRoute()
            }
        }

        container.addView(composeView)
    }

    private fun showOrdersInContainer() {
        val header = findViewById<View>(R.id.headerSection)
        header.visibility = View.GONE

        val container = findViewById<FrameLayout>(R.id.contentContainer)
        container.visibility = View.VISIBLE
        container.removeAllViews()
        restoreContentContainerDefaults(container)

        val params = container.layoutParams as? LinearLayout.LayoutParams
        if (params != null) {
            params.setMargins(0, 0, 0, 0)
            container.layoutParams = params
        }

        container.setBackgroundColor(Color.WHITE)

        val composeView = ComposeView(this)
        composeView.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        composeView.setContent {
            Dalından2Theme {
                OrdersRoute()
            }
        }

        container.addView(composeView)
    }

    private fun showProfileInContainer(focusOrders: Boolean = false) {
        val header = findViewById<View>(R.id.headerSection)
        header.visibility = View.GONE

        val container = findViewById<FrameLayout>(R.id.contentContainer)
        container.visibility = View.VISIBLE
        container.removeAllViews()
        restoreContentContainerDefaults(container)

        val params = container.layoutParams as? LinearLayout.LayoutParams
        if (params != null) {
            params.setMargins(0, 0, 0, 0)
            container.layoutParams = params
        }

        container.setBackgroundColor(Color.WHITE)

        val composeView = ComposeView(this)
        composeView.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        composeView.setContent {
            Dalından2Theme {
                ProfileRoute(focusOrders = focusOrders)
            }
        }

        container.addView(composeView)
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
    
    private fun onNavItemClicked(view: View, label: String) {
        selectNavItem(view)
        
        view.animate()
            .scaleX(0.9f)
            .scaleY(0.9f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(100)
                    .start()
            }
            .start()
        
        Toast.makeText(this, "$label seçildi", Toast.LENGTH_SHORT).show()
    }
    
    private fun selectNavItem(view: View) {
        selectedNavItem?.alpha = 1.0f
        
        selectedNavItem = view
        view.alpha = 0.7f
    }
}
