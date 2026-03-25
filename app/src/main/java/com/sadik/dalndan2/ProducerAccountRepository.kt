package com.sadik.dalndan2

import android.content.Context

object ProducerAccountRepository {
    private const val PREFS_NAME = "producer_account_prefs"
    private const val KEY_PREFIX_CREATED_AT = "created_at_"

    fun getOrCreateCreatedAt(context: Context, cityName: String): Long {
        val key = KEY_PREFIX_CREATED_AT + normalizeCity(cityName)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getLong(key, 0L)
        if (existing > 0L) return existing

        val now = System.currentTimeMillis()
        prefs.edit().putLong(key, now).apply()
        return now
    }

    private fun normalizeCity(cityName: String): String = cityName.trim().lowercase()
}
