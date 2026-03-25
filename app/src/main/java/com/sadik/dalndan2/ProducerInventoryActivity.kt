@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.sadik.dalndan2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadik.dalndan2.ui.theme.Dalından2Theme

class ProducerInventoryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cityName = intent.getStringExtra("city_name").orEmpty()
        setContent {
            Dalından2Theme {
                ProducerInventoryScreen(
                    cityName = cityName,
                    onBack = { finish() },
                )
            }
        }
    }
}

@Composable
private fun StockStepperButton(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) Color(0xFF8B5E34) else Color(0xFFBCAAA4)),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(34.dp)) {
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private data class ParsedProductTitle(
    val baseTitle: String,
    val stockAmount: Int,
    val stockUnit: String,
)

private fun parseProductTitle(title: String): ParsedProductTitle {
    val regex = Regex("""^(.*)\((\d+)\s+([^)]+)\)\s*$""")
    val match = regex.matchEntire(title.trim())
    if (match != null) {
        val base = match.groupValues[1].trim()
        val amount = match.groupValues[2].toIntOrNull() ?: 0
        val unit = match.groupValues[3].trim().ifBlank { "Adet" }
        return ParsedProductTitle(baseTitle = base, stockAmount = amount, stockUnit = unit)
    }
    return ParsedProductTitle(baseTitle = title.trim(), stockAmount = 0, stockUnit = "Adet")
}

private fun updateTitleStock(title: String, newStockAmount: Int): String {
    val parsed = parseProductTitle(title)
    val safeAmount = newStockAmount.coerceAtLeast(0)
    return "${parsed.baseTitle} ($safeAmount ${parsed.stockUnit})"
}

@Composable
private fun ProducerInventoryScreen(
    cityName: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var refreshTick by remember { mutableStateOf(0) }

    val products = remember(refreshTick) { ProductRepository.getProducts(context, cityName) }
    val total = products.size
    val activeCount = products.count { it.isVisible }
    val passiveCount = total - activeCount

    val grouped = remember(products) {
        products
            .withIndex()
            .groupBy(
                keySelector = { it.value.categoryTitle.ifBlank { "Diğer" } },
                valueTransform = { it.index to it.value },
            )
            .toList()
            .sortedBy { it.first }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF7F2ED), Color(0xFFFFFCF8))
                )
            )
    ) {
        CenterAlignedTopAppBar(
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = Color(0xFF6D4C41))
                }
            },
            title = {
                Text(
                    text = "Stok Yönetimi",
                    color = Color(0xFF5D4037),
                    fontWeight = FontWeight.SemiBold
                )
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF5B3A2F), Color(0xFF8B5E34), Color(0xFFD4A373))
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (cityName.isBlank()) "Mağaza Stoğun" else "$cityName Stoğu",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ürünlerini kategori bazında yönet, aktif/pasif durumunu tek dokunuşla değiştir.",
                            color = Color(0xFFFFF3E0),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StockStatPill("Toplam", total.toString(), Modifier.weight(1f))
                            StockStatPill("Aktif", activeCount.toString(), Modifier.weight(1f))
                            StockStatPill("Pasif", passiveCount.toString(), Modifier.weight(1f))
                        }
                    }
                }
            }

            if (grouped.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE7D8C8))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF4E7DA)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF8B5E34))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Bu şehirde henüz ürün yok",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF4E342E),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                grouped.forEach { (category, itemsInCategory) ->
                    item {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF4E342E),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                        )
                    }

                    items(itemsInCategory, key = { it.first }) { (index, item) ->
                        val parsedTitle = parseProductTitle(item.title)
                        InventoryProductCard(
                            item = item,
                            stockAmount = parsedTitle.stockAmount,
                            stockUnit = parsedTitle.stockUnit,
                            onToggleVisibility = {
                                val updated = item.copy(isVisible = !item.isVisible)
                                ProductRepository.replaceProduct(context, cityName, index, updated)
                                val msg = if (updated.isVisible) "Ürün aktife alındı" else "Ürün pasife alındı"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                refreshTick += 1
                            },
                            onDecreaseStock = {
                                if (parsedTitle.stockAmount <= 0) {
                                    Toast.makeText(context, "Stok zaten 0", Toast.LENGTH_SHORT).show()
                                    return@InventoryProductCard
                                }
                                val updated = item.copy(title = updateTitleStock(item.title, parsedTitle.stockAmount - 1))
                                ProductRepository.replaceProduct(context, cityName, index, updated)
                                refreshTick += 1
                            },
                            onIncreaseStock = {
                                val updated = item.copy(title = updateTitleStock(item.title, parsedTitle.stockAmount + 1))
                                ProductRepository.replaceProduct(context, cityName, index, updated)
                                refreshTick += 1
                            }
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun StockStatPill(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = Color.White, fontWeight = FontWeight.Bold)
            Text(title, color = Color(0xFFFFE0B2), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun InventoryProductCard(
    item: ProductItem,
    stockAmount: Int,
    stockUnit: String,
    onToggleVisibility: () -> Unit,
    onDecreaseStock: () -> Unit,
    onIncreaseStock: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE7D8C8), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF4E342E),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = item.priceText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF6D4C41)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (item.isVisible) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (item.isVisible) "Aktif" else "Pasif",
                        color = if (item.isVisible) Color(0xFF2E7D32) else Color(0xFFC62828),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF6EBDD))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Stok",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF6D4C41),
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StockStepperButton(
                        label = "−",
                        onClick = onDecreaseStock,
                        enabled = stockAmount > 0,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "$stockAmount $stockUnit",
                        color = Color(0xFF4E342E),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(10.dp))
                    StockStepperButton(
                        label = "+",
                        onClick = onIncreaseStock,
                        enabled = true,
                    )
                }
            }

            Button(
                onClick = onToggleVisibility,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (item.isVisible) Color(0xFF8B5E34) else Color(0xFF2E7D32)
                )
            ) {
                Text(
                    text = if (item.isVisible) "Pasife Al" else "Aktife Al",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
