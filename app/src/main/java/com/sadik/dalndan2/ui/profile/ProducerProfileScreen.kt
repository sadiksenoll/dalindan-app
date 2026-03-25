@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.sadik.dalndan2.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadik.dalndan2.R
import java.util.Locale

data class MonthlyEarningUi(
    val label: String,
    val amount: Double,
)

@Composable
fun ProducerProfileScreen(
    onBack: () -> Unit,
    initialStoreName: String = "Anadolu Lezzet Dükkanım",
    averageRating: Double,
    reviewCount: Int,
    deliveredOrdersCount: Int,
    currentMonthLabel: String,
    currentMonthEarnings: Double,
    earningsHistory: List<MonthlyEarningUi>,
    onCampaigns: () -> Unit,
    onInventory: () -> Unit,
    onWorkshop: () -> Unit,
    onStoreSettings: () -> Unit,
) {
    val rusticBrown = colorResource(id = R.color.rustic_brown)

    var showEditDialog by remember { mutableStateOf(false) }
    var storeName by remember { mutableStateOf(initialStoreName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F2ED))
    ) {
        CenterAlignedTopAppBar(
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = rusticBrown)
                }
            },
            title = {
                Text("Üretici Profili", color = rusticBrown, fontWeight = FontWeight.SemiBold)
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF3E2723), Color(0xFF6D4C41), Color(0xFFB07A4A))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = storeName,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Mağaza bilgilerini ve operasyon ayarlarını buradan yönet",
                                color = Color(0xFFFFE0B2),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val ratingText = if (reviewCount == 0) "—" else String.format(Locale("tr", "TR"), "%.1f", averageRating)
                        val monthlyText = String.format(Locale("tr", "TR"), "%.2f ₺", currentMonthEarnings)
                        ProducerStat(ratingText, "Puan", Modifier.weight(1f))
                        ProducerStat(deliveredOrdersCount.toString(), "Teslim", Modifier.weight(1f))
                        ProducerStat(monthlyText, currentMonthLabel, Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E1C17)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Profili Düzenle", color = Color.White)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProducerActionRow(Icons.Default.Notifications, "Kampanyalar", "Öne çıkarma ve indirim yönet", Color(0xFFFFF3E0), onCampaigns)
                    ProducerActionRow(Icons.Default.Home, "Stok Yönetimi", "Ürün miktarı ve görünürlük", Color(0xFFE8F5E9), onInventory)
                    ProducerActionRow(Icons.Default.LocationOn, "Üretimhane", "Üretim alanı fotoğraflarını yönet", Color(0xFFE3F2FD), onWorkshop)
                    ProducerActionRow(Icons.Default.Info, "Mağaza Ayarları", "Logo, açıklama ve iletişim", Color(0xFFF3E5F5), onStoreSettings)
                }
            }

            Spacer(Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Kazançlarım",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    if (earningsHistory.isEmpty()) {
                        Text(
                            text = "Henüz kazanç geçmişi yok.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF795548)
                        )
                    } else {
                        var selectedMonthIndex by remember(earningsHistory) { mutableStateOf(0) }
                        val selectedMonth = earningsHistory.getOrElse(selectedMonthIndex) { earningsHistory.first() }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(earningsHistory) { index, month ->
                                val selected = selectedMonthIndex == index
                                TextButton(
                                    onClick = { selectedMonthIndex = index },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.textButtonColors(
                                        containerColor = if (selected) Color(0xFF8B5E34) else Color(0xFFF5EFE8),
                                        contentColor = if (selected) Color.White else Color(0xFF5D4037)
                                    )
                                ) {
                                    Text(
                                        text = month.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedMonth.label} kazancı",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF5D4037),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = String.format(Locale("tr", "TR"), "%.2f ₺", selectedMonth.amount),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showEditDialog) {
        EditProducerDialog(
            initialStoreName = storeName,
            onDismiss = { showEditDialog = false },
            onSave = { newName ->
                if (newName.isNotBlank()) storeName = newName
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun ProducerStat(value: String, title: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .height(68.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.18f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, color = Color.White, fontWeight = FontWeight.Bold)
            Text(title, color = Color(0xFFFFE0B2), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ProducerActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    iconBg: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF5D4037))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = Color(0xFF3E2723))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EditProducerDialog(
    initialStoreName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var storeName by remember(initialStoreName) { mutableStateOf(initialStoreName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Üretici Profil Düzenle", fontWeight = FontWeight.Bold)
        },
        text = {
            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                label = { Text("Mağaza Adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(storeName) }) { Text("Kaydet") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}
