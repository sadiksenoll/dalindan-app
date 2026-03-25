package com.sadik.dalndan2

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadik.dalndan2.ui.theme.Dalından2Theme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class ProducerPanelStats(
    val totalProducts: Int,
    val activeProducts: Int,
    val passiveProducts: Int,
    val distinctCategories: Int,
    val monthlyEarnings: Double,
    val monthlyLabel: String,
)

class ProducerPanelActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val cityName = intent.getStringExtra("city_name").orEmpty()
        val cityImageRes = intent.getIntExtra("city_image_res", 0)

        val products = ProductRepository.getProducts(this, cityName)
        val now = Calendar.getInstance()
        val orders = OrderRepository.getOrders(this)
        val monthlyOrders = orders.filter { order ->
            order.status != OrderStatus.CANCELLED &&
                (cityName.isBlank() || order.cityName.equals(cityName, ignoreCase = true)) &&
                Calendar.getInstance().apply { timeInMillis = order.createdAtMillis }.let { c ->
                    c.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                        c.get(Calendar.MONTH) == now.get(Calendar.MONTH)
                }
        }
        val monthlyEarnings = monthlyOrders.sumOf { it.totalPrice }
        val monthLabel = SimpleDateFormat("MMMM yyyy", Locale("tr", "TR"))
            .format(now.time)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("tr", "TR")) else it.toString() }

        val stats = ProducerPanelStats(
            totalProducts = products.size,
            activeProducts = products.count { it.isVisible },
            passiveProducts = products.count { !it.isVisible },
            distinctCategories = products.map { it.categoryTitle.trim() }.filter { it.isNotBlank() }.distinct().size,
            monthlyEarnings = monthlyEarnings,
            monthlyLabel = monthLabel,
        )

        setContent {
            Dalından2Theme {
                ProducerPanelScreen(
                    cityName = cityName.ifBlank { "Mağaza" },
                    stats = stats,
                    onBack = { finish() },
                    onAddProduct = {
                        startActivity(
                            Intent(this, AddProductActivity::class.java).apply {
                                putExtra("city_name", cityName)
                            }
                        )
                    },
                    onOpenShopPreview = {
                        startActivity(
                            Intent(this, UreticiActivity::class.java).apply {
                                putExtra("city_name", cityName)
                                putExtra("city_image_res", cityImageRes)
                                putExtra("is_producer", false)
                            }
                        )
                    },
                    onOpenProfile = {
                        startActivity(
                            Intent(this, ProducerProfileActivity::class.java).apply {
                                putExtra("city_name", cityName)
                            }
                        )
                    },
                    onOpenOrders = {
                        Toast.makeText(this, "Sipariş yönetimi yakında burada", Toast.LENGTH_SHORT).show()
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProducerPanelScreen(
    cityName: String,
    stats: ProducerPanelStats,
    onBack: () -> Unit,
    onAddProduct: () -> Unit,
    onOpenShopPreview: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenOrders: () -> Unit,
) {
    val rusticBrown = colorResource(id = R.color.rustic_brown)
    val earth50 = colorResource(id = R.color.earth_brown_50)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(earth50)
    ) {
        CenterAlignedTopAppBar(
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = rusticBrown)
                }
            },
            title = {
                Text(
                    text = "Üretici Paneli",
                    color = rusticBrown,
                    fontWeight = FontWeight.SemiBold
                )
            }
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF5D4037), Color(0xFFD4A373))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Text(
                                text = "$cityName için premium yönetim alanı",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Ürünlerini yönet, mağazanı büyüt, vitrini optimize et.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFF9ECE1)
                            )
                        }
                    }
                }
            }

            item {
                StatCard("Toplam Ürün", stats.totalProducts.toString(), Color(0xFF4E342E))
            }
            item {
                StatCard("Aktif Ürün", stats.activeProducts.toString(), Color(0xFF2E7D32))
            }
            item {
                StatCard("Pasif Ürün", stats.passiveProducts.toString(), Color(0xFFEF6C00))
            }
            item {
                StatCard("Kategori", stats.distinctCategories.toString(), Color(0xFF6A1B9A))
            }
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                val earningsText = String.format(Locale("tr", "TR"), "%.2f ₺", stats.monthlyEarnings)
                StatCard("${stats.monthlyLabel} Kazanç", earningsText, Color(0xFF2E7D32))
            }

            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Text(
                    text = "Hızlı İşlemler",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF5D4037),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            item {
                ActionCard(
                    title = "Ürün Ekle",
                    subtitle = "Yeni ürününü vitrine al",
                    icon = Icons.Default.Add,
                    tint = Color(0xFF8D6E63),
                    onClick = onAddProduct
                )
            }
            item {
                ActionCard(
                    title = "Mağazam",
                    subtitle = "Müşteri görünümünü aç",
                    icon = Icons.Default.Home,
                    tint = Color(0xFF1565C0),
                    onClick = onOpenShopPreview
                )
            }
            item {
                ActionCard(
                    title = "Profil",
                    subtitle = "Üretici profil ayarları",
                    icon = Icons.Default.Person,
                    tint = Color(0xFF6A1B9A),
                    onClick = onOpenProfile
                )
            }
            item {
                ActionCard(
                    title = "Siparişler",
                    subtitle = "Sipariş yönetim merkezi",
                    icon = Icons.Default.Notifications,
                    tint = Color(0xFF2E7D32),
                    onClick = onOpenOrders
                )
            }

            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                Spacer(Modifier.height(12.dp + with(androidx.compose.ui.platform.LocalDensity.current) {
                    WindowInsets.navigationBars.getBottom(this).toDp()
                }))
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    accent: Color,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF8D6E63)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint)
            }
            Spacer(Modifier.size(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color(0xFF3E2723), fontWeight = FontWeight.SemiBold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF7B5E57)
                )
            }
        }
    }
}
