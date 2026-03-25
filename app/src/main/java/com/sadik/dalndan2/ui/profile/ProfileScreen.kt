@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.sadik.dalndan2.ui.profile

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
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
import com.sadik.dalndan2.AddressBookRepository
import com.sadik.dalndan2.Order
import com.sadik.dalndan2.OrderRepository
import com.sadik.dalndan2.OrderStatus
import com.sadik.dalndan2.R
import com.sadik.dalndan2.SavedAddress
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileRoute(
    onBack: (() -> Unit)? = null,
    focusOrders: Boolean = false,
) {
    ProfileScreen(onBack = onBack, focusOrders = focusOrders)
}

@Composable
fun ProfileScreen(
    onBack: (() -> Unit)? = null,
    focusOrders: Boolean = false,
    onEditProfile: (() -> Unit)? = null,
    onNavigateToOrders: (() -> Unit)? = null,
    onNavigateToNotifications: (() -> Unit)? = null,
    onNavigateToSecurity: (() -> Unit)? = null,
    onNavigateToAbout: (() -> Unit)? = null,
    onNavigateToPrivacy: (() -> Unit)? = null,
    onNavigateToTerms: (() -> Unit)? = null,
    onNavigateToContact: (() -> Unit)? = null,
    onNavigateToFavorites: (() -> Unit)? = null,
    onNavigateToAddresses: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val ordersCount = remember { runCatching { OrderRepository.getOrders(context).size }.getOrDefault(0) }
    var addressRefreshTick by remember { mutableStateOf(0) }
    val addresses = remember(addressRefreshTick) { AddressBookRepository.getAddresses(context) }
    var profileName by remember { mutableStateOf("Misafir Kullanıcı") }
    var profilePhone by remember { mutableStateOf("") }
    var profileEmail by remember { mutableStateOf("") }

    var showEditDialog by remember { mutableStateOf(false) }
    var showAddressBookSheet by remember { mutableStateOf(false) }
    var showAddAddressDialog by remember { mutableStateOf(false) }

    val rusticBrown = colorResource(id = R.color.rustic_brown)
    val earth900 = colorResource(id = R.color.earth_brown_900)
    val earth50 = colorResource(id = R.color.earth_brown_50)

    val bottomInset = WindowInsets.navigationBars

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(earth50)
    ) {
        CenterAlignedTopAppBar(
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = rusticBrown)
                    }
                }
            },
            title = {
                Text(
                    text = "Profil",
                    fontWeight = FontWeight.SemiBold,
                    color = rusticBrown
                )
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 96.dp)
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
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = profileName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = earth900
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Hesap bilgilerin ve siparişlerin burada",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatPill(
                            title = "Sipariş",
                            value = ordersCount.toString(),
                            icon = Icons.Default.Home,
                            onClick = { onNavigateToOrders?.invoke() }
                        )
                        StatPill(
                            title = "Bildirim",
                            value = "0",
                            icon = Icons.Default.Notifications,
                            onClick = { onNavigateToNotifications?.invoke() }
                        )
                        StatPill(
                            title = "Güvenlik",
                            value = "OK",
                            icon = Icons.Default.Lock,
                            onClick = { onNavigateToSecurity?.invoke() }
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = rusticBrown),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Profili Düzenle")
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Hızlı Erişim",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = earth900
                    )
                    Spacer(Modifier.height(12.dp))
                    MenuRow(
                        icon = Icons.Default.LocationOn,
                        iconBg = Color(0xFFE3F2FD),
                        iconTint = Color(0xFF1565C0),
                        title = "Adreslerim",
                        subtitle = "${addresses.size} kayıtlı adres",
                        onClick = {
                            showAddressBookSheet = true
                            onNavigateToAddresses?.invoke()
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                    MenuRow(
                        icon = Icons.Default.Notifications,
                        iconBg = Color(0xFFFFF3E0),
                        iconTint = Color(0xFFEF6C00),
                        title = "Bildirimler",
                        subtitle = "Bildirim ayarlarını yönet",
                        onClick = { onNavigateToNotifications?.invoke() }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Hakkımızda ve Destek",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = earth900
                    )
                    Spacer(Modifier.height(12.dp))

                    MenuRow(
                        icon = Icons.Default.Info,
                        iconBg = Color(0xFFE8F5E9),
                        iconTint = Color(0xFF2E7D32),
                        title = "Hakkımızda",
                        subtitle = "Dalından hikayemiz",
                        onClick = { onNavigateToAbout?.invoke() }
                    )
                    Spacer(Modifier.height(10.dp))
                    MenuRow(
                        icon = Icons.Default.Lock,
                        iconBg = Color(0xFFE0F2F1),
                        iconTint = Color(0xFF00695C),
                        title = "Gizlilik Politikası",
                        subtitle = "Veri güvenliği ve gizlilik",
                        onClick = { onNavigateToPrivacy?.invoke() }
                    )
                    Spacer(Modifier.height(10.dp))
                    MenuRow(
                        icon = Icons.Default.Info,
                        iconBg = Color(0xFFF1F8E9),
                        iconTint = Color(0xFF558B2F),
                        title = "Kullanım Şartları",
                        subtitle = "Üyelik sözleşmesi",
                        onClick = { onNavigateToTerms?.invoke() }
                    )
                    Spacer(Modifier.height(10.dp))
                    MenuRow(
                        icon = Icons.Default.Phone,
                        iconBg = Color(0xFFFFFDE7),
                        iconTint = Color(0xFFF57F17),
                        title = "İletişim ve Destek",
                        subtitle = "Yardım merkezi ve iletişim",
                        onClick = { onNavigateToContact?.invoke() }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Dalından - Yöresel Ürünler",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = earth900
                    )
                    Text(
                        text = "v1.0.0 • Tüm hakları saklıdır © 2024",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showEditDialog) {
                EditProfileDialog(
                    initialName = profileName.takeIf { it != "Misafir Kullanıcı" } ?: "",
                    initialPhone = profilePhone,
                    initialEmail = profileEmail,
                    onDismiss = { showEditDialog = false },
                    onSave = { name, phone, email ->
                        if (name.isNotBlank()) profileName = name
                        profilePhone = phone
                        profileEmail = email
                        showEditDialog = false
                        onEditProfile?.invoke()
                    }
                )
            }

            if (showAddressBookSheet) {
                AddressBookSheet(
                    addresses = addresses,
                    onDismiss = { showAddressBookSheet = false },
                    onAddAddress = { showAddAddressDialog = true },
                    onDeleteAddress = { id ->
                        AddressBookRepository.deleteAddress(context, id)
                        addressRefreshTick += 1
                    }
                )
            }

            if (showAddAddressDialog) {
                AddAddressDialog(
                    onDismiss = { showAddAddressDialog = false },
                    onSave = { title, fullName, phone, address ->
                        AddressBookRepository.addAddress(
                            context = context,
                            title = title,
                            fullName = fullName,
                            phone = phone,
                            address = address,
                        )
                        addressRefreshTick += 1
                        showAddAddressDialog = false
                        showAddressBookSheet = true
                    }
                )
            }

            Spacer(Modifier.height(12.dp))
            Spacer(Modifier.height(with(LocalDensity.current) { bottomInset.getBottom(this).toDp() }))
        }
    }
}

@Composable
private fun AddressBookSheet(
    addresses: List<SavedAddress>,
    onDismiss: () -> Unit,
    onAddAddress: () -> Unit,
    onDeleteAddress: (Long) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Adreslerim",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF3E2723),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Siparişte hızlı seçim için kayıtlı adreslerini yönet.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B5E57)
            )

            Button(
                onClick = onAddAddress,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5E34)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Yeni Adres Ekle", color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            if (addresses.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
                ) {
                    Text(
                        text = "Henüz kayıtlı adres yok.",
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF6D4C41)
                    )
                }
            } else {
                addresses.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE7D8C8), RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF4E342E),
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = { onDeleteAddress(item.id) }) {
                                    Text("Sil", color = Color(0xFFC62828), fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text(item.fullName, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5D4037))
                            Text(item.phone, style = MaterialTheme.typography.bodySmall, color = Color(0xFF6D4C41))
                            Text(item.address, style = MaterialTheme.typography.bodySmall, color = Color(0xFF6D4C41))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddAddressDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, fullName: String, phone: String, address: String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text("Yeni Adres", color = Color(0xFF3E2723), fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Adres Başlığı") }, singleLine = true)
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Ad Soyad") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telefon") }, singleLine = true)
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Adres") }, minLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotBlank() && phone.isNotBlank() && address.isNotBlank()) {
                        onSave(title, fullName, phone, address)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5E34))
            ) {
                Text("Kaydet", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}

@Composable
private fun OrdersPremiumCard(
    orders: List<Order>,
    highlighted: Boolean,
    onSeeAllClick: () -> Unit,
) {
    var selectedOrder by remember { mutableStateOf<Order?>(null) }
    val sectionBg = if (highlighted) Color(0xFFFFF4EA) else Color.White
    val sectionBorder = if (highlighted) Color(0xFFD4A373) else Color(0xFFF1E6DA)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, sectionBorder, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = sectionBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlighted) 6.dp else 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF4E7DA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = Color(0xFF8B5E34)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Siparişlerim",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723)
                        )
                        Text(
                            text = "Canlı sipariş durum takibi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TextButton(onClick = onSeeAllClick) {
                    Text("Tümü", color = Color(0xFF8B5E34), fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(12.dp))

            if (orders.isEmpty()) {
                Text(
                    text = "Henüz siparişin yok. İlk siparişini verdiğinde burada sipariş takip kartı görünecek.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                orders.take(3).forEachIndexed { index, order ->
                    SingleOrderCard(
                        order = order,
                        onDetailClick = { selectedOrder = order }
                    )
                    if (index < 2 && index < orders.lastIndex) {
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }

    selectedOrder?.let { order ->
        CustomerOrderDetailSheet(
            order = order,
            onDismiss = { selectedOrder = null }
        )
    }
}

@Composable
private fun SingleOrderCard(
    order: Order,
    onDetailClick: () -> Unit,
) {
    val formatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")) }
    val createdText = formatter.format(Date(order.createdAtMillis))
    val totalText = String.format(Locale("tr", "TR"), "%.2f ₺", order.totalPrice)
    val status = remember(order.createdAtMillis, order.statusCode) { statusFor(order.status) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sipariş • $createdText",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF6D4C41),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "${order.items.size} ürün • $totalText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Sipariş Detayı",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF3E2723),
                fontWeight = FontWeight.Bold
            )
            Text("Tarih: $createdText", color = Color(0xFF6D4C41), style = MaterialTheme.typography.bodySmall)
            Text("Ad Soyad: ${order.fullName}", color = Color(0xFF5D4037), style = MaterialTheme.typography.bodyMedium)
            Text("Telefon: ${order.phone}", color = Color(0xFF5D4037), style = MaterialTheme.typography.bodyMedium)
            Text("Adres: ${order.address}", color = Color(0xFF5D4037), style = MaterialTheme.typography.bodyMedium)
            if (order.note.isNotBlank()) {
                Text("Not: ${order.note}", color = Color(0xFF5D4037), style = MaterialTheme.typography.bodyMedium)
            }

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

            Text(
                text = "Genel Toplam: $totalText",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF3E2723),
                fontWeight = FontWeight.Bold
            )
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

@Composable
private fun StatPill(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .height(74.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F3EF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF6D4C41))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(value, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                Text(title, style = MaterialTheme.typography.labelSmall, color = Color(0xFF6D4C41))
            }
        }
    }
}

@Composable
private fun MenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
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
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF3E2723)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.Default.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialPhone: String,
    initialEmail: String,
    onDismiss: () -> Unit,
    onSave: (name: String, phone: String, email: String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var phone by remember(initialPhone) { mutableStateOf(initialPhone) }
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Profili Düzenle",
                fontWeight = FontWeight.Bold,
                color = colorResource(id = R.color.rustic_brown)
            )
        },
        text = {
            Column {
                Text(
                    "Profil bilgilerinizi güncelleyin",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ad Soyad") },
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telefon") },
                    leadingIcon = { Icon(Icons.Default.Phone, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-posta") },
                    leadingIcon = { Icon(Icons.Default.Email, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, phone, email) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colorResource(id = R.color.rustic_brown)
                )
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        },
        containerColor = Color.White
    )
}

