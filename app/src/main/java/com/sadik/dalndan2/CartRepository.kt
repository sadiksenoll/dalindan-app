package com.sadik.dalndan2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class CartItem(
    val title: String,
    val unit: String,
    val quantity: Double,
    val unitPrice: Double,
    val imageUri: String? = null,
    val imageRes: Int? = null,
)

object CartRepository {
    private const val PREFS_NAME = "cart_prefs"
    private const val KEY_CART_ITEMS = "cart_items"
    private const val KEY_CART_LOCKED_CITY = "cart_locked_city"

    sealed class AddToCartResult {
        data object Added : AddToCartResult()
        data class BlockedByCity(val lockedCity: String) : AddToCartResult()
    }

    private fun load(context: Context): MutableList<CartItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CART_ITEMS, null) ?: return mutableListOf()
        return runCatching {
            val arr = JSONArray(raw)
            val list = mutableListOf<CartItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                list.add(
                    CartItem(
                        title = obj.optString("title"),
                        unit = obj.optString("unit"),
                        quantity = obj.optDouble("quantity"),
                        unitPrice = obj.optDouble("unitPrice"),
                        imageUri = obj.optString("imageUri").takeIf { it.isNotBlank() },
                        imageRes = obj.optInt("imageRes").takeIf { it != 0 },
                    )
                )
            }
            list
        }.getOrElse { mutableListOf() }
    }

    private fun normalizeCity(cityName: String): String {
        return cityName.trim()
    }

    private fun getLockedCity(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val items = load(context)
        if (items.isEmpty()) {
            prefs.edit().remove(KEY_CART_LOCKED_CITY).apply()
            return null
        }
        return prefs.getString(KEY_CART_LOCKED_CITY, null)?.takeIf { it.isNotBlank() }
    }

    private fun setLockedCity(context: Context, cityName: String?) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (cityName.isNullOrBlank()) {
            prefs.edit().remove(KEY_CART_LOCKED_CITY).apply()
        } else {
            prefs.edit().putString(KEY_CART_LOCKED_CITY, normalizeCity(cityName)).apply()
        }
    }

    private fun persist(context: Context, items: List<CartItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("title", item.title)
            obj.put("unit", item.unit)
            obj.put("quantity", item.quantity)
            obj.put("unitPrice", item.unitPrice)
            obj.put("imageUri", item.imageUri ?: "")
            obj.put("imageRes", item.imageRes ?: 0)
            arr.put(obj)
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CART_ITEMS, arr.toString())
            .apply()
    }

    fun getItems(context: Context): List<CartItem> {
        return load(context)
    }

    fun getLockedCityName(context: Context): String? {
        return getLockedCity(context)
    }

    fun tryAddItem(context: Context, cityName: String, newItem: CartItem): AddToCartResult {
        val normalized = normalizeCity(cityName)
        val lockedCity = getLockedCity(context)

        if (!lockedCity.isNullOrBlank() && !lockedCity.equals(normalized, ignoreCase = true)) {
            return AddToCartResult.BlockedByCity(lockedCity = lockedCity)
        }

        val items = load(context)

        if (items.isEmpty()) {
            setLockedCity(context, normalized)
        }

        val index = items.indexOfFirst {
            it.title == newItem.title && it.unit == newItem.unit && it.unitPrice == newItem.unitPrice
        }

        if (index >= 0) {
            val current = items[index]
            items[index] = current.copy(quantity = current.quantity + newItem.quantity)
        } else {
            items.add(0, newItem)
        }

        persist(context, items)
        return AddToCartResult.Added
    }

    fun addItem(context: Context, newItem: CartItem) {
        tryAddItem(context = context, cityName = "", newItem = newItem)
    }

    fun clear(context: Context) {
        persist(context, emptyList())
        setLockedCity(context, null)
    }
}
