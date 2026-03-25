package com.sadik.dalndan2

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class UreticiCityListActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_uretici_cities)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val recycler = findViewById<RecyclerView>(R.id.recyclerProducerCities)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.setHasFixedSize(true)

        val cities = listOf(
            UreticiItem(
                name = "Trabzon Mağazası",
                tagline = "Karadeniz yöresel ürünleri",
                ratingText = "Şehri Aç",
                imageRes = R.drawable.trabzonn
            ),
            UreticiItem(
                name = "Kars Mağazası",
                tagline = "Peynir ve süt ürünleri",
                ratingText = "Şehri Aç",
                imageRes = R.drawable.karss
            ),
            UreticiItem(
                name = "Aydın Mağazası",
                tagline = "Ege lezzetleri",
                ratingText = "Şehri Aç",
                imageRes = R.drawable.aydnn
            ),
            UreticiItem(
                name = "Osmaniye Mağazası",
                tagline = "Doğal yöresel tatlar",
                ratingText = "Şehri Aç",
                imageRes = R.drawable.osmm
            ),
            UreticiItem(
                name = "Hatay Mağazası",
                tagline = "Zengin mutfak ürünleri",
                ratingText = "Şehri Aç",
                imageRes = R.drawable.hatayy
            )
        )

        recycler.adapter = UreticiAdapter(cities) { item ->
            val cityName = item.name.replace(" Mağazası", "")
            startActivity(
                Intent(this, UreticiActivity::class.java).apply {
                    putExtra("city_name", cityName)
                    putExtra("city_image_res", item.imageRes)
                }
            )
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }
}
