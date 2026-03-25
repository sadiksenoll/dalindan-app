package com.sadik.dalndan2

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sadik.dalndan2.ui.profile.MonthlyEarningUi
import com.sadik.dalndan2.ui.profile.ProducerProfileScreen
import com.sadik.dalndan2.ui.theme.Dalından2Theme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ProducerProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cityName = intent.getStringExtra("city_name").orEmpty()
        val initialStoreName = if (cityName.isBlank()) {
            "Anadolu Lezzet Dükkanım"
        } else {
            "$cityName Üretici Mağazası"
        }

        val producerCreatedAt = ProducerAccountRepository.getOrCreateCreatedAt(this, cityName)
        val reviews = WorkshopReviewRepository.getReviews(this, cityName)
        val averageRating = if (reviews.isEmpty()) {
            0.0
        } else {
            reviews.map { (it.packagingStars + it.productStars) / 2.0 }.average()
        }

        val cityOrders = OrderRepository.getOrders(this)
            .filter { cityName.isBlank() || it.cityName.equals(cityName, ignoreCase = true) }

        val deliveredOrders = cityOrders
            .filter { it.status == OrderStatus.DELIVERED }

        val earningsOrders = cityOrders
            .filter { it.status != OrderStatus.CANCELLED }

        val now = Calendar.getInstance()
        val currentMonthLabel = SimpleDateFormat("MMMM yyyy", Locale("tr", "TR"))
            .format(now.time)
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("tr", "TR")) else it.toString() }

        val currentMonthEarnings = earningsOrders
            .filter { order ->
                Calendar.getInstance().apply { timeInMillis = order.createdAtMillis }.let { c ->
                    c.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                        c.get(Calendar.MONTH) == now.get(Calendar.MONTH)
                }
            }
            .sumOf { it.totalPrice }

        val monthKeyFormat = SimpleDateFormat("yyyy-MM", Locale.US)
        val monthLabelFormat = SimpleDateFormat("MMMM yyyy", Locale("tr", "TR"))
        val deliveredByMonth = earningsOrders.groupBy { order ->
            monthKeyFormat.format(java.util.Date(order.createdAtMillis))
        }.mapValues { entry -> entry.value.sumOf { it.totalPrice } }

        val history = mutableListOf<MonthlyEarningUi>()
        val cursor = Calendar.getInstance().apply {
            timeInMillis = producerCreatedAt
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val end = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }

        while (!cursor.after(end)) {
            val key = monthKeyFormat.format(cursor.time)
            val label = monthLabelFormat.format(cursor.time)
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("tr", "TR")) else it.toString() }
            history.add(
                MonthlyEarningUi(
                    label = label,
                    amount = deliveredByMonth[key] ?: 0.0,
                )
            )
            cursor.add(Calendar.MONTH, 1)
        }

        val earningsHistory = history.reversed()

        setContent {
            Dalından2Theme {
                ProducerProfileScreen(
                    initialStoreName = initialStoreName,
                    averageRating = averageRating,
                    reviewCount = reviews.size,
                    deliveredOrdersCount = deliveredOrders.size,
                    currentMonthLabel = currentMonthLabel,
                    currentMonthEarnings = currentMonthEarnings,
                    earningsHistory = earningsHistory,
                    onBack = { finish() },
                    onCampaigns = { toast("Kampanyalar yakında") },
                    onInventory = {
                        startActivity(
                            Intent(this, ProducerInventoryActivity::class.java).apply {
                                putExtra("city_name", cityName)
                            }
                        )
                    },
                    onWorkshop = {
                        startActivity(
                            Intent(this, ProducerWorkshopActivity::class.java).apply {
                                putExtra("city_name", cityName)
                            }
                        )
                    },
                    onStoreSettings = { toast("Mağaza ayarları yakında") },
                )
            }
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
