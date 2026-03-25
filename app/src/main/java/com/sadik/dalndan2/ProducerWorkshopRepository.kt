package com.sadik.dalndan2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object ProducerWorkshopRepository {
    private const val PREFS_NAME = "producer_workshop_prefs"
    private const val KEY_PHOTOS_BY_CITY = "photos_by_city"

    private fun normalizeCity(cityName: String): String {
        return cityName.trim().ifBlank { "Genel" }
    }

    fun getPhotos(context: Context, cityName: String): List<String> {
        val root = loadRoot(context)
        val key = normalizeCity(cityName)
        val arr = root.optJSONArray(key) ?: return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val value = arr.optString(i)
            if (value.isNotBlank()) list.add(value)
        }
        return list
    }

    fun addPhoto(context: Context, cityName: String, uri: String) {
        if (uri.isBlank()) return
        val root = loadRoot(context)
        val key = normalizeCity(cityName)
        val arr = root.optJSONArray(key) ?: JSONArray()
        arr.put(0, uri)
        root.put(key, arr)
        persist(context, root)
    }

    fun removePhoto(context: Context, cityName: String, uri: String) {
        val root = loadRoot(context)
        val key = normalizeCity(cityName)
        val old = root.optJSONArray(key) ?: return
        val updated = JSONArray()
        for (i in 0 until old.length()) {
            val value = old.optString(i)
            if (value.isNotBlank() && value != uri) {
                updated.put(value)
            }
        }
        root.put(key, updated)
        persist(context, root)
    }

    fun setPhotos(context: Context, cityName: String, photos: List<String>) {
        val root = loadRoot(context)
        val key = normalizeCity(cityName)
        val arr = JSONArray()
        photos.forEach { uri ->
            if (uri.isNotBlank()) arr.put(uri)
        }
        root.put(key, arr)
        persist(context, root)
    }

    private fun loadRoot(context: Context): JSONObject {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PHOTOS_BY_CITY, null)
        return runCatching { JSONObject(raw ?: "{}") }.getOrElse { JSONObject() }
    }

    private fun persist(context: Context, root: JSONObject) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PHOTOS_BY_CITY, root.toString())
            .apply()
    }
}
