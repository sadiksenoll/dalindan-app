@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.sadik.dalndan2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.sadik.dalndan2.ui.theme.Dalından2Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ProducerWorkshopActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cityName = intent.getStringExtra("city_name").orEmpty()
        val editable = intent.getBooleanExtra("editable", true)
        setContent {
            Dalından2Theme {
                ProducerWorkshopScreen(
                    cityName = cityName,
                    editable = editable,
                    onBack = { finish() }
                )
            }
        }
    }
}

@Composable
private fun TestPhotoButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D4C41))
    ) {
        Text("$label Numara", color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun ProducerWorkshopScreen(
    cityName: String,
    editable: Boolean,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var refreshTick by remember { mutableStateOf(0) }

    val savedPhotos = remember(refreshTick) {
        ProducerWorkshopRepository.getPhotos(context, cityName)
    }
    var draftPhotos by remember(refreshTick) { mutableStateOf(savedPhotos) }
    val hasChanges = remember(savedPhotos, draftPhotos) { savedPhotos != draftPhotos }
    val reviews = remember(refreshTick) { WorkshopReviewRepository.getReviews(context, cityName) }
    val testPhotoResources = remember {
        listOf(
            1 to R.drawable.trabzonn,
            2 to R.drawable.giris1,
            3 to R.drawable.kkahvalti,
            4 to R.drawable.hatayy,
            5 to R.drawable.kars,
        )
    }

    fun addTestPhoto(resId: Int) {
        val testUri = "android.resource://${context.packageName}/$resId"
        draftPhotos = listOf(testUri) + draftPhotos
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            draftPhotos = listOf(uri.toString()) + draftPhotos
        }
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
                    text = "Üretimhane",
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
                            text = "Üretimhane",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (editable) {
                            Text(
                                text = "Dükkanına ait üretim alanı fotoğraflarını burada yayınla ve güven ver.",
                                color = Color(0xFFFFF3E0),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        if (editable) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { picker.launch(arrayOf("image/*")) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E1C17)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Fotoğraf Ekle", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                                Button(
                                    onClick = {
                                        ProducerWorkshopRepository.setPhotos(context, cityName, draftPhotos)
                                        Toast.makeText(context, "Üretimhane fotoğrafları kaydedildi", Toast.LENGTH_SHORT).show()
                                        refreshTick += 1
                                    },
                                    enabled = hasChanges,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5E34)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Kaydet", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Text(
                                text = "Test Fotoğrafları",
                                color = Color(0xFFFFE0B2),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                testPhotoResources.take(3).forEach { (index, resId) ->
                                    TestPhotoButton(
                                        label = index.toString(),
                                        modifier = Modifier.weight(1f),
                                        onClick = { addTestPhoto(resId) }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                testPhotoResources.drop(3).forEach { (index, resId) ->
                                    TestPhotoButton(
                                        label = index.toString(),
                                        modifier = Modifier.weight(1f),
                                        onClick = { addTestPhoto(resId) }
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                            }

                            if (hasChanges) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = { draftPhotos = savedPhotos }) {
                                        Text("Değişiklikleri Geri Al", color = Color(0xFFFFE0B2), fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (draftPhotos.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFE7D8C8), RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF4E7DA)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF8B5E34))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Henüz üretimhane fotoğrafı yok",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF4E342E),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Fotoğraf ekleyerek müşterilere üretim alanını göster.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF7B5E57)
                            )
                        }
                    }
                }
            } else {
                item {
                    val cardWidth = (LocalConfiguration.current.screenWidthDp - 32).dp
                    val sliderState = rememberLazyListState()
                    val scope = rememberCoroutineScope()

                    LaunchedEffect(draftPhotos, editable) {
                        if (editable || draftPhotos.size < 2) return@LaunchedEffect
                        while (true) {
                            delay(3200)
                            if (!sliderState.isScrollInProgress) {
                                val next = (sliderState.firstVisibleItemIndex + 1) % draftPhotos.size
                                sliderState.animateScrollToItem(next)
                            }
                        }
                    }

                    if (editable) {
                        Text(
                            text = "Üretimhane Fotoğrafları",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF4E342E),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                        )
                    }

                    Box(modifier = Modifier.fillMaxWidth()) {
                        LazyRow(
                            state = sliderState,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(draftPhotos) { photoUri ->
                                WorkshopPhotoCard(
                                    uri = photoUri,
                                    editable = editable,
                                    modifier = Modifier.width(cardWidth),
                                    onRemove = {
                                        draftPhotos = draftPhotos.filterNot { it == photoUri }
                                    }
                                )
                            }
                        }

                        if (draftPhotos.size > 1) {
                            PremiumSliderArrow(
                                left = true,
                                onClick = {
                                    scope.launch {
                                        val prev = if (sliderState.firstVisibleItemIndex <= 0) {
                                            draftPhotos.lastIndex
                                        } else {
                                            sliderState.firstVisibleItemIndex - 1
                                        }
                                        sliderState.animateScrollToItem(prev)
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 8.dp)
                            )
                            PremiumSliderArrow(
                                left = false,
                                onClick = {
                                    scope.launch {
                                        val next = (sliderState.firstVisibleItemIndex + 1) % draftPhotos.size
                                        sliderState.animateScrollToItem(next)
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 8.dp)
                            )
                        }
                    }
                }
            }

            item {
                WorkshopReviewsCard(reviews = reviews)
            }

            item {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PremiumSliderArrow(
    left: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3C55B)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        IconButton(onClick = onClick, modifier = Modifier.size(30.dp)) {
            Icon(
                imageVector = if (left) Icons.Default.KeyboardArrowLeft else Icons.Default.KeyboardArrowRight,
                contentDescription = if (left) "Önceki fotoğraf" else "Sonraki fotoğraf",
                tint = Color(0xFF4E342E)
            )
        }
    }
}

@Composable
private fun WorkshopPhotoCard(
    uri: String,
    editable: Boolean,
    modifier: Modifier = Modifier,
    onRemove: () -> Unit,
) {
    Card(
        modifier = modifier
            .height(240.dp)
            .border(1.dp, Color(0xFFE7D8C8), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp)),
                factory = { ctx ->
                    ImageView(ctx).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    }
                },
                update = { imageView ->
                    val parsed = Uri.parse(uri)
                    val loaded = runCatching {
                        if (parsed.scheme == "android.resource") {
                            val resId = parsed.lastPathSegment?.toIntOrNull()
                            if (resId != null) {
                                imageView.setImageResource(resId)
                            } else {
                                imageView.setImageURI(parsed)
                            }
                        } else {
                            imageView.setImageURI(parsed)
                        }
                        imageView.drawable != null
                    }.getOrDefault(false)

                    if (!loaded) {
                        imageView.setImageDrawable(null)
                        imageView.setBackgroundColor(android.graphics.Color.parseColor("#F4E7DA"))
                    }
                }
            )

            if (editable) {
                TextButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color.White.copy(alpha = 0.88f), RoundedCornerShape(999.dp))
                ) {
                    Text("Kaldır", color = Color(0xFF8B5E34), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun WorkshopReviewsCard(reviews: List<WorkshopReview>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE7D8C8), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF8))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Müşteri Yorumları",
                style = MaterialTheme.typography.titleSmall,
                color = Color(0xFF4E342E),
                fontWeight = FontWeight.Bold
            )

            if (reviews.isEmpty()) {
                Text(
                    text = "Henüz yorum yok. Teslim edilen siparişlerden sonra değerlendirmeler burada görünür.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF7B5E57)
                )
            } else {
                reviews.take(12).forEach { review ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = review.customerName,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF3E2723),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Paketleme: ${"★".repeat(review.packagingStars)}  •  Ürün: ${"★".repeat(review.productStars)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF8B5E34),
                                fontWeight = FontWeight.SemiBold
                            )
                            if (review.comment.isNotBlank()) {
                                Text(
                                    text = review.comment,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF5D4037)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
