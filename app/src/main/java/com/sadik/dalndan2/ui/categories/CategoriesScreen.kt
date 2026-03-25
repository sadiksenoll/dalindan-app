@file:OptIn(ExperimentalMaterial3Api::class)

package com.sadik.dalndan2.ui.categories

import android.net.Uri
import android.widget.Toast
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.sadik.dalndan2.CartItem
import com.sadik.dalndan2.CartRepository
import com.sadik.dalndan2.CityProductItem
import com.sadik.dalndan2.ProductItem
import com.sadik.dalndan2.ProductRepository
import com.sadik.dalndan2.ProductTitleFormatter
import com.sadik.dalndan2.R
import java.util.Locale
import kotlin.math.roundToInt

data class CategoryItem(
    val id: String,
    val title: String,
    @DrawableRes val imageRes: Int,
)

@Composable
fun CategoriesRoute(
    onCategoryClick: (CategoryItem) -> Unit = {}
) {
    CategoriesScreen(onCategoryClick = onCategoryClick)
}

@Composable
fun CategoriesScreen(
    onCategoryClick: (CategoryItem) -> Unit
) {
    val context = LocalContext.current
    val allCategories = remember {
        listOf(
            CategoryItem("koy_kahvaltilik", "Köy Kahvaltılığı", R.drawable.kkahvalti),
            CategoryItem("yayla_sut", "Yayla Süt Ürünleri", R.drawable.st),
            CategoryItem("recel_pekmez", "Ev Yapımı Reçel & Pekmez", R.drawable.recel),
            CategoryItem("koy_bali", "Köy Balı & Arıcılık Ürünleri", R.drawable.ari),
            CategoryItem("bahce_urun", "Bahçe Ürünleri\nKurutmalık • Salçalık", R.drawable.sal),
            CategoryItem("baharat_aktar", "Yöresel Baharatlar & Aktar", R.drawable.baharat),
            CategoryItem("yoresel_tatli", "Yöresel Tatlılar", R.drawable.tt),
            CategoryItem("sehir_unlu", "Şehirlerin Ünlü Lezzetleri", R.drawable.s),
            CategoryItem("karadeniz", "Karadeniz’den", R.drawable.k),
            CategoryItem("ege", "Ege’den", R.drawable.e),
            CategoryItem("ic_anadolu", "İç Anadolu’dan", R.drawable.c),
            CategoryItem("dogu_anadolu", "Doğu Anadolu’dan", R.drawable.d),
            CategoryItem("guneydogu", "Güneydoğu’dan", R.drawable.gn),
            CategoryItem("akdeniz", "Akdeniz’den", R.drawable.aa),
            CategoryItem("hediyelik", "Hediyelik Yöresel Paketler", R.drawable.h),
        )
    }

    var query by remember { mutableStateOf("") }

    val filtered = remember(query, allCategories) {
        if (query.isBlank()) allCategories
        else allCategories.filter { it.title.contains(query, ignoreCase = true) }
    }

    val quickChips = remember {
        listOf("Şehirler", "Hediyelik", "Kahvaltılık", "Tatlı", "Bölgesel", "Organik", "Sıcak", "Taze")
    }
    var selectedChip by remember { mutableStateOf<String?>(null) }

    val rusticBrown = colorResource(id = R.color.rustic_brown)
    val bottomInset = with(LocalDensity.current) {
        WindowInsets.navigationBars.getBottom(this).toDp()
    }

    fun normalizeCategoryId(title: String): String {
        return title
            .trim()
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

    fun productCategoryId(p: ProductItem): String {
        if (p.categoryId.isNotBlank()) return p.categoryId
        if (p.categoryTitle.isNotBlank()) return normalizeCategoryId(p.categoryTitle)
        val fromTitle = Regex(" - (.+?) \\\\(").find(p.title)?.groupValues?.getOrNull(1)?.trim().orEmpty()
        return if (fromTitle.isNotBlank()) normalizeCategoryId(fromTitle) else ""
    }

    var selectedCategory by remember { mutableStateOf<CategoryItem?>(null) }
    var categoryProducts by remember { mutableStateOf<List<CityProductItem>>(emptyList()) }
    var selectedProductForDetail by remember { mutableStateOf<CityProductItem?>(null) }
    var categoryProductQuery by remember { mutableStateOf("") }

    val filteredCategoryProducts = remember(categoryProducts, categoryProductQuery) {
        if (categoryProductQuery.isBlank()) {
            categoryProducts
        } else {
            val q = categoryProductQuery.trim()
            categoryProducts.filter {
                ProductTitleFormatter.forCustomer(it.product.title).contains(q, ignoreCase = true) ||
                    it.cityName.contains(q, ignoreCase = true)
            }
        }
    }

    LaunchedEffect(selectedCategory) {
        val cat = selectedCategory
        if (cat == null) {
            categoryProducts = emptyList()
            return@LaunchedEffect
        }
        val all = ProductRepository.getAllProductsWithCity(context)
        categoryProducts = all
            .filter { it.product.isVisible }
            .filter { productCategoryId(it.product) == cat.id }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        CenterAlignedTopAppBar(
            navigationIcon = {
                if (selectedCategory != null) {
                    IconButton(onClick = {
                        selectedCategory = null
                        categoryProductQuery = ""
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = rusticBrown)
                    }
                }
            },
            title = {
                val title = selectedCategory?.title ?: "Kategoriler"
                Text(title, fontWeight = FontWeight.SemiBold, color = rusticBrown)
            }
        )

        if (selectedCategory != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFAF4)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = rusticBrown)
                        Spacer(Modifier.width(12.dp))
                        TextField(
                            value = categoryProductQuery,
                            onValueChange = { categoryProductQuery = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = { Text("Bu kategoride ürün ara...") },
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                        if (categoryProductQuery.isNotEmpty()) {
                            IconButton(onClick = { categoryProductQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            if (categoryProducts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Bu kategoride henüz ürün yok",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    AssistChip(
                        onClick = { selectedCategory = null },
                        label = { Text("Kategorilere dön") }
                    )
                }
            } else if (filteredCategoryProducts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Aramana uygun ürün bulunamadı",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    AssistChip(
                        onClick = { categoryProductQuery = "" },
                        label = { Text("Aramayı temizle") }
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = bottomInset + 96.dp)
                ) {
                    items(
                        filteredCategoryProducts,
                        key = { it.cityName + it.product.title + it.product.priceText + it.product.imageUri }
                    ) { cityProduct ->
                        ProductCardPremium(
                            cityProduct = cityProduct,
                            onClick = { selectedProductForDetail = cityProduct }
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = rusticBrown)
                        Spacer(Modifier.width(12.dp))
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = { Text("Kategori ara...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickChips.forEach { label ->
                        FilterChip(
                            selected = selectedChip == label,
                            onClick = {
                                selectedChip = if (selectedChip == label) null else label
                                query = if (selectedChip == null) "" else label
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = rusticBrown.copy(alpha = 0.2f),
                                selectedLabelColor = rusticBrown
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = bottomInset + 96.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    CategoryCard(
                        item = item,
                        onClick = {
                            selectedCategory = item
                            onCategoryClick(item)
                        }
                    )
                }
            }
        }

        selectedProductForDetail?.let { cityProduct ->
            ProductDetailBottomSheet(
                cityProduct = cityProduct,
                onDismiss = { selectedProductForDetail = null }
            )
        }
    }
}

@Composable
private fun ProductCardPremium(
    cityProduct: CityProductItem,
    onClick: () -> Unit,
) {
    val product = cityProduct.product
    val displayTitle = ProductTitleFormatter.forCustomer(product.title)
    val rusticBrown = colorResource(id = R.color.rustic_brown)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.1f)
            ) {
                val uri = product.imageUri?.takeIf { it.isNotBlank() }
                if (uri != null) {
                    AndroidView(
                        factory = { ctx ->
                            ImageView(ctx).apply {
                                scaleType = ImageView.ScaleType.CENTER_CROP
                                setImageURI(Uri.parse(uri))
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = product.imageRes ?: R.drawable.trabzonn),
                        contentDescription = product.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .height(56.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xCC1B0F0A))
                            )
                        )
                )

                Text(
                    text = displayTitle,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.priceText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = rusticBrown,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(8.dp))
                AssistChip(
                    onClick = { },
                    label = { Text("📍 ${cityProduct.cityName}") }
                )
            }
        }
    }
}

@Composable
private fun ProductDetailBottomSheet(
    cityProduct: CityProductItem,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val rusticBrown = colorResource(id = R.color.rustic_brown)
    val product = cityProduct.product
    val displayTitle = ProductTitleFormatter.forCustomer(product.title)
    val (unit, unitPrice) = parseUnitAndUnitPrice(product.priceText)

    var quantityText by remember { mutableStateOf("1") }
    var blockedCity by remember { mutableStateOf<String?>(null) }

    val quantity = quantityText.replace(",", ".").toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val totalPriceText = if (unitPrice == null) {
        "—"
    } else {
        String.format(Locale("tr", "TR"), "%.2f ₺", unitPrice * quantity)
    }

    fun changeQuantity(increase: Boolean) {
        val step = if (unit.equals("Adet", ignoreCase = true)) 1.0 else 0.5
        val next = if (increase) quantity + step else (quantity - step).coerceAtLeast(step)
        quantityText = formatQuantity(next)
    }

    fun addToCart() {
        if (unitPrice == null) {
            Toast.makeText(context, "Fiyat okunamadı", Toast.LENGTH_SHORT).show()
            return
        }

        val result = CartRepository.tryAddItem(
            context = context,
            cityName = cityProduct.cityName,
            newItem = CartItem(
                title = displayTitle,
                unit = unit,
                quantity = quantity,
                unitPrice = unitPrice,
                imageUri = product.imageUri,
                imageRes = product.imageRes,
            )
        )

        when (result) {
            is CartRepository.AddToCartResult.Added -> {
                Toast.makeText(context, "Sepete eklendi", Toast.LENGTH_SHORT).show()
                onDismiss()
            }

            is CartRepository.AddToCartResult.BlockedByCity -> {
                blockedCity = result.lockedCity
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(Color(0xFFF4ECE2), RoundedCornerShape(20.dp))
            ) {
                val uri = product.imageUri?.takeIf { it.isNotBlank() }
                if (uri != null) {
                    AndroidView(
                        factory = { ctx ->
                            ImageView(ctx).apply {
                                scaleType = ImageView.ScaleType.CENTER_CROP
                                setImageURI(Uri.parse(uri))
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = product.imageRes ?: R.drawable.trabzonn),
                        contentDescription = displayTitle,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF2C1A13),
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "📍 ${cityProduct.cityName}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF6E4A3C)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = product.priceText,
                style = MaterialTheme.typography.titleMedium,
                color = rusticBrown,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Miktar ($unit)",
                color = colorResource(id = R.color.earth_brown_700),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { changeQuantity(false) },
                    modifier = Modifier
                        .width(48.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, colorResource(id = R.color.earth_brown_200))
                ) {
                    Text("−", color = colorResource(id = R.color.earth_brown_900), fontWeight = FontWeight.Bold)
                }
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { input ->
                        val normalized = input.replace(',', '.')
                        if (normalized.isBlank() || normalized.toDoubleOrNull() != null) {
                            quantityText = input
                        }
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = colorResource(id = R.color.earth_brown_900),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorResource(id = R.color.earth_brown_200),
                        unfocusedBorderColor = colorResource(id = R.color.earth_brown_200),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        cursorColor = colorResource(id = R.color.earth_brown_900)
                    )
                )
                OutlinedButton(
                    onClick = { changeQuantity(true) },
                    modifier = Modifier
                        .width(48.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, colorResource(id = R.color.earth_brown_200))
                ) {
                    Text("+", color = colorResource(id = R.color.earth_brown_900), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(14.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, colorResource(id = R.color.earth_brown_100))
            ) {
                Text(
                    text = totalPriceText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    color = colorResource(id = R.color.rustic_brown),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = { addToCart() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(id = R.color.nav_yellow),
                    contentColor = colorResource(id = R.color.earth_brown_900)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Sepete Ekle",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(18.dp))
        }
    }

    blockedCity?.let { lockedCity ->
        AlertDialog(
            onDismissRequest = { blockedCity = null },
            title = { Text("Sepet sadece tek şehirden") },
            text = {
                Text(
                    "Sepetinde şu an $lockedCity şehrinden ürün var. ${cityProduct.cityName} için sepeti temizlemek ister misin?"
                )
            },
            dismissButton = {
                TextButton(onClick = { blockedCity = null }) {
                    Text("Vazgeç")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        blockedCity = null
                        CartRepository.clear(context)
                        addToCart()
                    }
                ) {
                    Text("Sepeti Temizle")
                }
            }
        )
    }
}

private fun parseUnitAndUnitPrice(priceText: String): Pair<String, Double?> {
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

private fun formatQuantity(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.roundToInt().toString()
    } else {
        value.toString()
    }
}

@Composable
private fun CategoryCard(
    item: CategoryItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = item.imageRes),
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .height(64.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xB33E2723))
                        )
                    )
            )

            Text(
                text = item.title,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
