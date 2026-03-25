@file:OptIn(ExperimentalMaterial3Api::class)

package com.sadik.dalndan2.ui.orders

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sadik.dalndan2.Order
import com.sadik.dalndan2.OrderRepository
import com.sadik.dalndan2.OrderStatus
import com.sadik.dalndan2.R
import com.sadik.dalndan2.WorkshopReviewRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val whatsappPhoneE164 = "905010266971"

@Composable
fun OrdersRoute() {
    OrdersScreen()
}

@Composable
fun OrdersScreen() {
    val context = LocalContext.current
    var refreshTick by remember { mutableStateOf(0) }
    val orders = remember(refreshTick) { runCatching { OrderRepository.getOrders(context) }.getOrDefault(emptyList()) }
    var selectedOrder by remember { mutableStateOf<Order?>(null) }
    var reviewOrder by remember { mutableStateOf<Order?>(null) }
    var cancelOrder by remember { mutableStateOf<Order?>(null) }
    val rusticBrown = colorResource(id = R.color.rustic_brown)
    val earth50 = colorResource(id = R.color.earth_brown_50)
    val warmSurface = Color(0xFFFFF8F1)
    val bottomInset = WindowInsets.navigationBars

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(earth50, warmSurface)
                )
            )
    ) {
        CenterAlignedTopAppBar(
            title = {
                Text(
                    text = "Siparişlerim",
                    color = rusticBrown,
                    fontWeight = FontWeight.SemiBold
                )
            }
        )

        if (orders.isEmpty()) {
            EmptyOrdersPremium()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OrdersHeroCard()
                }
                items(orders, key = { it.createdAtMillis }) { order ->
                    SingleOrderPremiumCard(
                        order = order,
                        onDetailClick = { selectedOrder = order },
                        onConfirmDelivered = { reviewOrder = order },
                        onCancelRequest = { cancelOrder = order }
                    )
                }
                item {
                    Spacer(Modifier.height(with(LocalDensity.current) { bottomInset.getBottom(this).toDp() } + 92.dp))
                }
            }
        }

        selectedOrder?.let { order ->
            CustomerOrderDetailSheet(
                order = order,
                onDismiss = { selectedOrder = null }
            )
        }

        reviewOrder?.let { order ->
            DeliveryReviewSheet(
                order = order,
                onDismiss = { reviewOrder = null },
                onSubmit = { packagingStars, productStars, comment ->
                    val updated = OrderRepository.updateOrderStatus(
                        context = context,
                        createdAtMillis = order.createdAtMillis,
                        status = OrderStatus.DELIVERED,
                    )
                    if (updated) {
                        WorkshopReviewRepository.addReview(
                            context = context,
                            orderId = order.createdAtMillis,
                            cityName = order.cityName,
                            customerName = order.fullName,
                            packagingStars = packagingStars,
                            productStars = productStars,
                            comment = comment,
                        )
                        refreshTick += 1
                    }
                    reviewOrder = null
                }
            )
        }

        cancelOrder?.let { order ->
            AlertDialog(
                onDismissRequest = { cancelOrder = null },
                title = { Text("Siparişi İptal Et") },
                text = { Text("Bu siparişi iptal etmek istediğine emin misin?") },
                confirmButton = {
                    Button(
                        onClick = {
                            val updated = OrderRepository.updateOrderStatus(
                                context = context,
                                createdAtMillis = order.createdAtMillis,
                                status = OrderStatus.CANCELLED,
                            )
                            if (updated) {
                                openWhatsappCancellationMessage(context, order)
                                Toast.makeText(context, "Sipariş iptal edildi", Toast.LENGTH_SHORT).show()
                                refreshTick += 1
                            }
                            cancelOrder = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                    ) {
                        Text("İptal Et", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { cancelOrder = null }) {
                        Text("Vazgeç")
                    }
                }
            )
        }
    }
}

@Composable
private fun OrdersHeroCard() {
    Text(
        text = "Canlı Sipariş Takibi",
        style = MaterialTheme.typography.titleMedium,
        color = Color(0xFF5D4037),
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 2.dp)
    )
}

@Composable
private fun EmptyOrdersPremium() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF4E7DA)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF8B5E34))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Henüz siparişin yok",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF4E342E),
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Sipariş verdiğinde bu sayfada anlık durum takibi göreceksin.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF795548)
                )
            }
        }
    }
}

@Composable
private fun SingleOrderPremiumCard(
    order: Order,
    onDetailClick: () -> Unit,
    onConfirmDelivered: () -> Unit,
    onCancelRequest: () -> Unit,
) {
    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")) }
    val createdText = formatter.format(Date(order.createdAtMillis))
    val totalText = String.format(Locale("tr", "TR"), "%.2f ₺", order.totalPrice)
    val status = remember(order.createdAtMillis, order.statusCode) { statusFor(order.status) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE6D5C3), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF4E7DA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF8B5E34))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Sipariş • $createdText",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF5D4037),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${order.items.size} ürün • $totalText",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(status.bg)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = status.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = status.text,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            OrderStepTimeline(activeStep = status.step)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
                val canCancel = order.status == OrderStatus.PLACED || order.status == OrderStatus.APPROVED
                if (canCancel) {
                    Button(
                        onClick = onCancelRequest,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                    ) {
                        Text("İptal Et", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (order.status == OrderStatus.DISPATCHED && !WorkshopReviewRepository.hasReviewForOrder(LocalContext.current, order.createdAtMillis)) {
                    Button(
                        onClick = onConfirmDelivered,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                    ) {
                        Text("Teslim Aldım", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
                TextButton(onClick = onDetailClick) {
                    Text(
                        text = "Detay",
                        color = Color(0xFF8B5E34),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderStepTimeline(activeStep: Int) {
    val labels = listOf("Onaylandı", "Hazırlanıyor", "Yola Çıktı", "Teslim Edildi")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        labels.forEachIndexed { index, label ->
            val active = index <= activeStep
            val isPreparingOrOnTheWay = activeStep >= 2
            val circleColor = when {
                active && isPreparingOrOnTheWay && index == activeStep -> Color(0xFF2E7D32)
                active -> Color(0xFF8B5E34)
                else -> Color(0xFFD7CCC8)
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(circleColor)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) Color(0xFF5D4037) else Color(0xFF8D6E63),
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier
                        .height(14.dp)
                        .padding(horizontal = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun CustomerOrderDetailSheet(
    order: Order,
    onDismiss: () -> Unit,
) {
    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")) }
    val createdText = formatter.format(Date(order.createdAtMillis))
    val totalText = String.format(Locale("tr", "TR"), "%.2f ₺", order.totalPrice)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Sipariş Detayı",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text("Tarih: $createdText", color = Color(0xFF6D4C41), style = MaterialTheme.typography.bodySmall)
                Text("Ad Soyad: ${order.fullName}", color = Color(0xFF5D4037), style = MaterialTheme.typography.bodyMedium)
                Text("Telefon: ${order.phone}", color = Color(0xFF5D4037), style = MaterialTheme.typography.bodyMedium)
                Text("Adres: ${order.address}", color = Color(0xFF5D4037), style = MaterialTheme.typography.bodyMedium)
                if (order.note.isNotBlank()) {
                    Text("Not: ${order.note}", color = Color(0xFF5D4037), style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE7D8C8), RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ürünler",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF4E342E),
                            fontWeight = FontWeight.Bold
                        )
                        order.items.forEach { item ->
                            val lineTotal = item.quantity * item.unitPrice
                            val lineTotalText = String.format(Locale("tr", "TR"), "%.2f ₺", lineTotal)
                            Text(
                                text = "${item.title} • ${formatOrderQuantity(item.quantity)} ${item.unit} • $lineTotalText",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF5D4037)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Genel Toplam: $totalText",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

private fun formatOrderQuantity(quantity: Double): String {
    return if (quantity % 1.0 == 0.0) quantity.toInt().toString() else String.format(Locale("tr", "TR"), "%.2f", quantity)
}

private data class UiOrderStatus(
    val label: String,
    val bg: Color,
    val text: Color,
    val step: Int,
)

private fun statusFor(status: OrderStatus): UiOrderStatus {
    return when (status) {
        OrderStatus.PLACED -> UiOrderStatus(
            label = "Onaylandı",
            bg = Color(0xFFE3F2FD),
            text = Color(0xFF1565C0),
            step = 0,
        )

        OrderStatus.APPROVED -> UiOrderStatus(
            label = "Onaylandı",
            bg = Color(0xFFE8F5E9),
            text = Color(0xFF2E7D32),
            step = 0,
        )

        OrderStatus.PREPARING -> UiOrderStatus(
            label = status.label,
            bg = Color(0xFFFFF3E0),
            text = Color(0xFFEF6C00),
            step = 1,
        )

        OrderStatus.ON_THE_WAY -> UiOrderStatus(
            label = "Yola Çıktı",
            bg = Color(0xFFE8F5E9),
            text = Color(0xFF2E7D32),
            step = 2,
        )

        OrderStatus.DISPATCHED -> UiOrderStatus(
            label = status.label,
            bg = Color(0xFFE8F5E9),
            text = Color(0xFF2E7D32),
            step = 2,
        )

        OrderStatus.DELIVERED -> UiOrderStatus(
            label = "Teslim Edildi",
            bg = Color(0xFFE8F5E9),
            text = Color(0xFF2E7D32),
            step = 3,
        )

        OrderStatus.CANCELLED -> UiOrderStatus(
            label = status.label,
            bg = Color(0xFFFFEBEE),
            text = Color(0xFFC62828),
            step = 0,
        )
    }
}

private fun openWhatsappCancellationMessage(context: android.content.Context, order: Order) {
    val dateText = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date(order.createdAtMillis))
    val itemsText = order.items.joinToString(separator = "\n") { item ->
        val lineTotal = item.quantity * item.unitPrice
        val lineTotalText = String.format(Locale("tr", "TR"), "%.2f ₺", lineTotal)
        "- ${item.title} • ${formatOrderQuantity(item.quantity)} ${item.unit} • $lineTotalText"
    }
    val totalText = String.format(Locale("tr", "TR"), "%.2f ₺", order.totalPrice)

    val message = """
        Merhaba, siparişimi iptal etmek istiyorum.

        Sipariş Detayı:
        Tarih: $dateText
        Şehir: ${order.cityName}
        Ad Soyad: ${order.fullName}
        Telefon: ${order.phone}
        Adres: ${order.address}

        İlan/Sipariş Ürünleri:
        $itemsText

        Toplam: $totalText
    """.trimIndent()

    val encoded = Uri.encode(message)
    val uri = Uri.parse("https://wa.me/$whatsappPhoneE164?text=$encoded")

    val appIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.whatsapp")
    }

    val opened = runCatching {
        context.startActivity(appIntent)
        true
    }.getOrElse {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            true
        }.getOrDefault(false)
    }

    if (!opened) {
        Toast.makeText(context, "WhatsApp açılamadı", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun DeliveryReviewSheet(
    order: Order,
    onDismiss: () -> Unit,
    onSubmit: (packagingStars: Int, productStars: Int, comment: String) -> Unit,
) {
    var packagingStars by remember(order.createdAtMillis) { mutableStateOf(5) }
    var productStars by remember(order.createdAtMillis) { mutableStateOf(5) }
    var comment by remember(order.createdAtMillis) { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF5B3A2F), Color(0xFF8B5E34), Color(0xFFD4A373))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Teslimat Değerlendirmesi",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${order.cityName} üretimhanesi için puan ve yorum bırak.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFF3E0)
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StarRatingRow(
                        title = "Paketleme",
                        selected = packagingStars,
                        onSelect = { packagingStars = it }
                    )
                    StarRatingRow(
                        title = "Ürün Kalitesi",
                        selected = productStars,
                        onSelect = { productStars = it }
                    )

                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Yorumun") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Button(
                        onClick = { onSubmit(packagingStars, productStars, comment) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5E34)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Yorumu Gönder", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StarRatingRow(
    title: String,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF4E342E),
            fontWeight = FontWeight.SemiBold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..5).forEach { star ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (star <= selected) Color(0xFFFFE0B2) else Color(0xFFF5EFE8))
                        .clickable { onSelect(star) }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (star <= selected) "★" else "☆",
                        color = Color(0xFF8B5E34),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
