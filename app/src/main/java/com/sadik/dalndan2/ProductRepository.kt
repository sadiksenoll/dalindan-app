package com.sadik.dalndan2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class CityProductItem(
    val cityName: String,
    val product: ProductItem,
)

object ProductRepository {
    private const val PREFS_NAME = "producer_products_prefs"
    private const val KEY_PRODUCTS_BY_CITY = "products_by_city"

    private val productsByCity = mutableMapOf<String, MutableList<ProductItem>>()
    private var isLoaded = false

    private fun normalizeCity(cityName: String): String {
        return cityName.trim().ifBlank { "Genel" }
    }

    private fun ensureLoaded(context: Context) {
        if (isLoaded) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PRODUCTS_BY_CITY, null)
        if (!raw.isNullOrBlank()) {
            val root = JSONObject(raw)
            root.keys().forEach { city ->
                val cityArray = root.optJSONArray(city) ?: JSONArray()
                val list = mutableListOf<ProductItem>()
                for (i in 0 until cityArray.length()) {
                    val obj = cityArray.optJSONObject(i) ?: continue
                    list.add(
                        ProductItem(
                            title = obj.optString("title"),
                            priceText = obj.optString("priceText"),
                            imageRes = obj.optInt("imageRes").takeIf { it != 0 },
                            imageUri = obj.optString("imageUri").takeIf { it.isNotBlank() },
                            isVisible = if (obj.has("isVisible")) obj.getBoolean("isVisible") else true,
                            categoryId = obj.optString("categoryId"),
                            categoryTitle = obj.optString("categoryTitle"),
                        )
                    )
                }
                productsByCity[city] = list
            }
        }
        isLoaded = true
    }

    private fun persist(context: Context) {
        val root = JSONObject()
        productsByCity.forEach { (city, list) ->
            val array = JSONArray()
            list.forEach { item ->
                val obj = JSONObject()
                obj.put("title", item.title)
                obj.put("priceText", item.priceText)
                obj.put("imageRes", item.imageRes ?: 0)
                obj.put("imageUri", item.imageUri ?: "")
                obj.put("isVisible", item.isVisible)
                obj.put("categoryId", item.categoryId)
                obj.put("categoryTitle", item.categoryTitle)
                array.put(obj)
            }
            root.put(city, array)
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PRODUCTS_BY_CITY, root.toString())
            .apply()
    }

    fun getProducts(context: Context, cityName: String): List<ProductItem> {
        ensureLoaded(context)
        val key = normalizeCity(cityName)
        return productsByCity[key]?.toList() ?: emptyList()
    }

    fun getAllProducts(context: Context): List<ProductItem> {
        ensureLoaded(context)
        return productsByCity.values.flatten()
    }

    fun getAllProductsWithCity(context: Context): List<CityProductItem> {
        ensureLoaded(context)
        return productsByCity.entries.flatMap { (city, list) ->
            list.map { product ->
                CityProductItem(cityName = city, product = product)
            }
        }
    }

    fun addProduct(context: Context, cityName: String, product: ProductItem) {
        ensureLoaded(context)
        val key = normalizeCity(cityName)
        val list = productsByCity.getOrPut(key) { mutableListOf() }
        list.add(0, product)
        persist(context)
    }

    fun removeProduct(context: Context, cityName: String, index: Int) {
        ensureLoaded(context)
        val key = normalizeCity(cityName)
        val list = productsByCity[key] ?: return
        if (index in list.indices) {
            list.removeAt(index)
            persist(context)
        }
    }

    fun replaceProduct(context: Context, cityName: String, index: Int, updated: ProductItem) {
        ensureLoaded(context)
        val key = normalizeCity(cityName)
        val list = productsByCity[key] ?: return
        if (index in list.indices) {
            list[index] = updated
            persist(context)
        }
    }
}
