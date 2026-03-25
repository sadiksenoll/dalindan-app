package com.sadik.dalndan2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class KategoriActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kategori)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewCategories)

        val categories = listOf(
            "Köy Kahvaltılığı",
            "Yayla Süt Ürünleri",
            "Ev Yapımı Reçel & Pekmez",
            "Köy Balı & Arıcılık Ürünleri",
            "Bahçe Ürünleri (Kurutmalık–Salçalık)",
            "Yöresel Baharatlar & Aktar",
            "Yöresel Tatlılar",
            "Şehirlerin Ünlü Lezzetleri",
            "Karadeniz’den",
            "Ege’den",
            "İç Anadolu’dan",
            "Doğu Anadolu’dan",
            "Güneydoğu’dan",
            "Akdeniz’den",
            "Hediyelik Yöresel Paketler"
        )

        recyclerView.layoutManager = GridLayoutManager(this, 2)
        recyclerView.adapter = KategoriAdapter(categories)
    }
}
