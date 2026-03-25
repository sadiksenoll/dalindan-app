package com.sadik.dalndan2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadik.dalndan2.ui.theme.Dalından2Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProducerOrdersActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cityName = intent.getStringExtra("city_name").orEmpty()
        setContent {
            Dalından2Theme {
                ProducerOrdersScreen(
                    cityName = cityName,
                    onBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProducerOrdersScreen(
    cityName: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var refreshToken by remember { mutableIntStateOf(0) }
    var selectedOrder by remember { mutableStateOf<Order?>(null) }

    val allOrders = remember(refreshToken) { OrderRepository.getOrders(context) }
    val orders = remember(allOrders, cityName) {
        if (cityName.isBlank()) allOrders
        else allOrders.filter { it.cityName.equals(cityName, ignoreCase = true) }
    }
    val rusticBrown = colorResource(id = R.color.rustic_brown)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F2E9))
    ) {
        CenterAlignedTopAppBar(
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = null, tint = rusticBrown)
                }
            },
            title = {
                Text(
                    text = "Siparişler",
                    color = rusticBrown,
                    fontWeight = FontWeight.SemiBold
                )
            }
        )

        if (orders.isEmpty()) {
            EmptyProducerOrdersCard()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                items(orders, key = { it.createdAtMillis }) { order ->
                    ProducerOrderCard(
                        order = order,
                        onClick = { selectedOrder = order }
                    )
                }
                item {
                    Spacer(Modifier.height(90.dp))
                }
            }
        }
    }

    selectedOrder?.let { order ->
        val latestOrder = orders.firstOrNull { it.createdAtMillis == order.createdAtMillis } ?: order
        ProducerOrderDetailSheet(
            order = latestOrder,
            onDismiss = { selectedOrder = null },
            onStatusUpdate = { newStatus ->
                val updated = OrderRepository.updateOrderStatus(
                    context = context,
                    createdAtMillis = latestOrder.createdAtMillis,
                    status = newStatus
                )
                if (updated) {
                    Toast.makeText(context, "Durum güncellendi: ${newStatus.label}", Toast.LENGTH_SHORT).show()
                    refreshToken += 1
                    selectedOrder = latestOrder.copy(statusCode = newStatus.code)
                } else {
                    Toast.makeText(context, "Durum güncellenemedi", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
private fun ProducerOrderCard(
    order: Order,
    onClick: () -> Unit,
) {
    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")) }
    val createdText = formatter.format(Date(order.createdAtMillis))
    val totalText = String.format(Locale("tr", "TR"), "%.2f ₺", order.totalPrice)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .border(1.dp, Color(0xFFE4D2C0), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Color(0xFFF4E7DA)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF8B5E34))
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.fullName,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF4E342E),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${order.items.size} ürün • $totalText",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6D4C41)
                    )
                }
                StatusBadge(status = order.status)
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Sipariş: $createdText",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7A5B46)
            )
            if (order.cityName.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Şehir: ${order.cityName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF7A5B46)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProducerOrderDetailSheet(
    order: Order,
    onDismiss: () -> Unit,
    onStatusUpdate: (OrderStatus) -> Unit,
) {
    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")) }
    val createdText = formatter.format(Date(order.createdAtMillis))
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = order.fullName,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF3E2723),
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Telefon: ${order.phone}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6D4C41)
                )
                Text(
                    text = "Adres: ${order.address}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6D4C41)
                )
                if (order.note.isNotBlank()) {
                    Text(
                        text = "Not: ${order.note}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF6D4C41)
                    )
                }
                Text(
                    text = "Tarih: $createdText",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8D6E63)
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
                    border = BorderStroke(1.dp, Color(0xFFE7D8C8))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Ürünler",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4E342E)
                        )
                        order.items.forEach { item ->
                            val qtyText = formatOrderQuantity(item.quantity)
                            val lineTotal = item.quantity * item.unitPrice
                            val lineTotalText = String.format(Locale("tr", "TR"), "%.2f ₺", lineTotal)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF3E2723),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$qtyText ${item.unit}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF795548)
                                    )
                                }
                                Text(
                                    text = lineTotalText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF8B5E34),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item {
                val totalText = String.format(Locale("tr", "TR"), "%.2f ₺", order.totalPrice)
                Text(
                    text = "Toplam: $totalText",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                val transitions = availableStatusTransitions(order.status)
                if (transitions.isNotEmpty()) {
                    Text(
                        text = "Durum Güncelle",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF4E342E),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        transitions.forEach { status ->
                            Button(
                                onClick = { onStatusUpdate(status) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5E34)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Home, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(status.label, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun StatusBadge(status: OrderStatus) {
    val bg = when (status) {
        OrderStatus.PLACED -> Color(0xFFE3F2FD)
        OrderStatus.APPROVED -> Color(0xFFE8F5E9)
        OrderStatus.PREPARING -> Color(0xFFFFF3E0)
        OrderStatus.ON_THE_WAY -> Color(0xFFE8F5E9)
        OrderStatus.DISPATCHED -> Color(0xFFE8F5E9)
        OrderStatus.DELIVERED -> Color(0xFFE8F5E9)
        OrderStatus.CANCELLED -> Color(0xFFFFEBEE)
    }
    val text = when (status) {
        OrderStatus.PLACED -> Color(0xFF1565C0)
        OrderStatus.APPROVED -> Color(0xFF2E7D32)
        OrderStatus.PREPARING -> Color(0xFFEF6C00)
        OrderStatus.ON_THE_WAY -> Color(0xFF2E7D32)
        OrderStatus.DISPATCHED -> Color(0xFF2E7D32)
        OrderStatus.DELIVERED -> Color(0xFF2E7D32)
        OrderStatus.CANCELLED -> Color(0xFFC62828)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = text,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun EmptyProducerOrdersCard() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Henüz gelen sipariş yok",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4E342E)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Yeni sipariş geldiğinde burada listelenecek.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF795548)
                )
            }
        }
    }
}

private fun availableStatusTransitions(status: OrderStatus): List<OrderStatus> {
    return when (status) {
        OrderStatus.PLACED, OrderStatus.APPROVED -> listOf(
            OrderStatus.PREPARING,
            OrderStatus.ON_THE_WAY,
            OrderStatus.DISPATCHED,
        )

        OrderStatus.PREPARING -> listOf(OrderStatus.ON_THE_WAY, OrderStatus.DISPATCHED)
        OrderStatus.ON_THE_WAY -> listOf(OrderStatus.DISPATCHED)
        OrderStatus.DISPATCHED -> emptyList()
        OrderStatus.DELIVERED -> emptyList()
        OrderStatus.CANCELLED -> emptyList()
    }
}

private fun formatOrderQuantity(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        String.format(Locale("tr", "TR"), "%.1f", value)
    }
}
