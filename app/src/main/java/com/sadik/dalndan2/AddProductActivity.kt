package com.sadik.dalndan2

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText

class AddProductActivity : ComponentActivity() {

    private var selectedImageUri: Uri? = null
    private lateinit var cityName: String

    private fun categoryIdFromTitle(title: String): String {
        val t = title.trim()
        return when (t) {
            "Köy Kahvaltılığı" -> "koy_kahvaltilik"
            "Yayla Süt Ürünleri" -> "yayla_sut"
            "Ev Yapımı Reçel & Pekmez" -> "recel_pekmez"
            "Köy Balı & Arıcılık Ürünleri" -> "koy_bali"
            "Bahçe Ürünleri" -> "bahce_urun"
            "Yöresel Baharatlar & Aktar" -> "baharat_aktar"
            "Yöresel Tatlılar" -> "yoresel_tatli"
            "Şehirlerin Ünlü Lezzetleri" -> "sehir_unlu"
            "Karadeniz'den" -> "karadeniz"
            "Ege'den" -> "ege"
            "İç Anadolu'dan" -> "ic_anadolu"
            "Doğu Anadolu'dan" -> "dogu_anadolu"
            "Güneydoğu'dan" -> "guneydogu"
            "Akdeniz'den" -> "akdeniz"
            "Hediyelik Yöresel Paketler" -> "hediyelik"
            else -> t
                .lowercase()
                .replace("ı", "i")
                .replace("ğ", "g")
                .replace("ü", "u")
                .replace("ş", "s")
                .replace("ö", "o")
                .replace("ç", "c")
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
        }
    }

    private fun persistPickedImage(uri: Uri): Uri? {
        return runCatching {
            val input = contentResolver.openInputStream(uri) ?: return null
            val folder = File(filesDir, "product_images")
            if (!folder.exists()) folder.mkdirs()
            val target = File(folder, "${UUID.randomUUID()}.jpg")

            input.use { inputStream ->
                FileOutputStream(target).use { output ->
                    inputStream.copyTo(output)
                }
            }

            Uri.fromFile(target)
        }.getOrNull()
    }

    private fun persistDrawableImage(drawableRes: Int): Uri? {
        return runCatching {
            val bitmap = BitmapFactory.decodeResource(resources, drawableRes) ?: return null
            val folder = File(filesDir, "product_images")
            if (!folder.exists()) folder.mkdirs()
            val target = File(folder, "sample_${UUID.randomUUID()}.jpg")

            FileOutputStream(target).use { output ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 95, output)
            }

            Uri.fromFile(target)
        }.getOrNull()
    }

    private fun applySelectedImage(uri: Uri?) {
        selectedImageUri = uri
        val image = findViewById<ImageView>(R.id.imageProductPreview)
        if (uri != null) {
            image.setImageURI(uri)
            findViewById<View>(R.id.textPhotoHint).visibility = View.GONE
        } else {
            image.setImageDrawable(null)
            findViewById<View>(R.id.textPhotoHint).visibility = View.VISIBLE
            Toast.makeText(this, "Fotoğraf yüklenemedi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyTestImage() {
        val testImageUri = persistDrawableImage(R.drawable.trabzonn)
        applySelectedImage(testImageUri)
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@registerForActivityResult
        applySelectedImage(persistPickedImage(uri))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        cityName = intent.getStringExtra("city_name") ?: ""

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        val categoryDropdown = findViewById<MaterialAutoCompleteTextView>(R.id.inputCategory)
        val categoryItems = listOf(
            "Köy Kahvaltılığı",
            "Yayla Süt Ürünleri",
            "Ev Yapımı Reçel & Pekmez",
            "Köy Balı & Arıcılık Ürünleri",
            "Bahçe Ürünleri",
            "Yöresel Baharatlar & Aktar",
            "Yöresel Tatlılar",
            "Şehirlerin Ünlü Lezzetleri",
            "Karadeniz'den",
            "Ege'den",
            "İç Anadolu'dan",
            "Doğu Anadolu'dan",
            "Güneydoğu'dan",
            "Akdeniz'den",
            "Hediyelik Yöresel Paketler"
        )
        categoryDropdown.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, categoryItems)
        )
        if (categoryDropdown.text.isNullOrBlank()) {
            categoryDropdown.setText(categoryItems.first(), false)
        }
        categoryDropdown.keyListener = null
        categoryDropdown.setOnClickListener { categoryDropdown.showDropDown() }

        findViewById<View>(R.id.btnSelectPhoto).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Ürün Fotoğrafı")
                .setItems(arrayOf("Galeriden Seç", "Test Fotoğrafı Kullan")) { _, which ->
                    when (which) {
                        0 -> pickImage.launch("image/*")
                        1 -> applyTestImage()
                    }
                }
                .show()
        }

        if (selectedImageUri == null) {
            applyTestImage()
        }

        findViewById<MaterialButton>(R.id.btnSaveProduct).setOnClickListener {
            val name = findViewById<TextInputEditText>(R.id.inputName).text?.toString()?.trim().orEmpty()
            val price = findViewById<TextInputEditText>(R.id.inputPrice).text?.toString()?.trim().orEmpty()
            val stock = findViewById<TextInputEditText>(R.id.inputStock).text?.toString()?.trim().orEmpty()
            val toggleUnit = findViewById<MaterialButtonToggleGroup>(R.id.toggleUnit)
            val unit = when (toggleUnit.checkedButtonId) {
                R.id.btnUnitGr -> "Gr"
                R.id.btnUnitAdet -> "Adet"
                R.id.btnUnitLitre -> "Litre"
                else -> "Kg"
            }
            val category = categoryDropdown.text?.toString()?.trim().orEmpty()

            if (selectedImageUri == null) {
                Toast.makeText(this, "Lütfen ürün fotoğrafı seç", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (name.isBlank()) {
                Toast.makeText(this, "Ürün adı boş olamaz", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (price.isBlank()) {
                Toast.makeText(this, "Fiyat boş olamaz", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (stock.isBlank()) {
                Toast.makeText(this, "Stok boş olamaz", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (category.isBlank()) {
                Toast.makeText(this, "Kategori seç", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isVisible = findViewById<SwitchMaterial>(R.id.switchVisibility).isChecked

            ProductRepository.addProduct(
                context = this,
                cityName = cityName,
                product = ProductItem(
                    title = "$name ($stock $unit)",
                    priceText = "$price TL / $unit",
                    imageUri = selectedImageUri.toString(),
                    isVisible = isVisible,
                    categoryId = categoryIdFromTitle(category),
                    categoryTitle = category,
                )
            )

            Toast.makeText(this, "Ürün mağazana eklendi", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
