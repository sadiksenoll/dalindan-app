package com.sadik.dalndan2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class WorkshopReview(
    val orderId: Long,
    val cityName: String,
    val customerName: String,
    val packagingStars: Int,
    val productStars: Int,
    val comment: String,
    val createdAtMillis: Long,
)

object WorkshopReviewRepository {
    private const val PREFS_NAME = "workshop_reviews_prefs"
    private const val KEY_REVIEWS = "reviews"

    private fun normalizeCity(cityName: String): String {
        return cityName.trim().ifBlank { "Genel" }
    }

    fun getReviews(context: Context, cityName: String): List<WorkshopReview> {
        val normalized = normalizeCity(cityName)
        return loadAll(context)
            .filter { it.cityName.equals(normalized, ignoreCase = true) }
            .sortedByDescending { it.createdAtMillis }
    }

    fun hasReviewForOrder(context: Context, orderId: Long): Boolean {
        return loadAll(context).any { it.orderId == orderId }
    }

    fun addReview(
        context: Context,
        orderId: Long,
        cityName: String,
        customerName: String,
        packagingStars: Int,
        productStars: Int,
        comment: String,
    ) {
        val normalized = normalizeCity(cityName)
        val reviews = loadAll(context).toMutableList()
        reviews.removeAll { it.orderId == orderId }
        reviews.add(
            0,
            WorkshopReview(
                orderId = orderId,
                cityName = normalized,
                customerName = customerName.ifBlank { "Müşteri" },
                packagingStars = packagingStars.coerceIn(1, 5),
                productStars = productStars.coerceIn(1, 5),
                comment = comment.trim(),
                createdAtMillis = System.currentTimeMillis(),
            )
        )
        persist(context, reviews)
    }

    private fun loadAll(context: Context): List<WorkshopReview> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_REVIEWS, null)
            ?: return emptyList()

        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val list = mutableListOf<WorkshopReview>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list.add(
                WorkshopReview(
                    orderId = obj.optLong("orderId"),
                    cityName = obj.optString("cityName"),
                    customerName = obj.optString("customerName"),
                    packagingStars = obj.optInt("packagingStars").coerceIn(1, 5),
                    productStars = obj.optInt("productStars").coerceIn(1, 5),
                    comment = obj.optString("comment"),
                    createdAtMillis = obj.optLong("createdAtMillis"),
                )
            )
        }
        return list
    }

    private fun persist(context: Context, reviews: List<WorkshopReview>) {
        val arr = JSONArray()
        reviews.forEach { review ->
            val obj = JSONObject()
            obj.put("orderId", review.orderId)
            obj.put("cityName", review.cityName)
            obj.put("customerName", review.customerName)
            obj.put("packagingStars", review.packagingStars)
            obj.put("productStars", review.productStars)
            obj.put("comment", review.comment)
            obj.put("createdAtMillis", review.createdAtMillis)
            arr.put(obj)
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_REVIEWS, arr.toString())
            .apply()
    }
}
