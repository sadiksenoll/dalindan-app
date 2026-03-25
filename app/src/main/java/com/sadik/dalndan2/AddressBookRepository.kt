package com.sadik.dalndan2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class SavedAddress(
    val id: Long,
    val title: String,
    val fullName: String,
    val phone: String,
    val address: String,
)

object AddressBookRepository {
    private const val PREFS_NAME = "address_book_prefs"
    private const val KEY_ADDRESSES = "addresses"

    fun getAddresses(context: Context): List<SavedAddress> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ADDRESSES, null)
            ?: return emptyList()

        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val list = mutableListOf<SavedAddress>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            list.add(
                SavedAddress(
                    id = obj.optLong("id", 0L),
                    title = obj.optString("title"),
                    fullName = obj.optString("fullName"),
                    phone = obj.optString("phone"),
                    address = obj.optString("address"),
                )
            )
        }
        return list
    }

    fun addAddress(
        context: Context,
        title: String,
        fullName: String,
        phone: String,
        address: String,
    ): SavedAddress {
        val trimmedTitle = title.trim()
        val normalizedTitle = if (trimmedTitle.isBlank()) {
            "Adres ${getAddresses(context).size + 1}"
        } else {
            trimmedTitle
        }

        val entry = SavedAddress(
            id = System.currentTimeMillis(),
            title = normalizedTitle,
            fullName = fullName.trim(),
            phone = phone.trim(),
            address = address.trim(),
        )

        val updated = listOf(entry) + getAddresses(context)
        persist(context, updated)
        return entry
    }

    fun deleteAddress(context: Context, id: Long) {
        val updated = getAddresses(context).filterNot { it.id == id }
        persist(context, updated)
    }

    fun ensureAddress(context: Context, fullName: String, phone: String, address: String) {
        val normalizedName = fullName.trim()
        val normalizedPhone = phone.trim()
        val normalizedAddress = address.trim()

        val exists = getAddresses(context).any {
            it.fullName.equals(normalizedName, ignoreCase = true) &&
                it.phone == normalizedPhone &&
                it.address.equals(normalizedAddress, ignoreCase = true)
        }
        if (exists) return

        addAddress(
            context = context,
            title = "Adres ${getAddresses(context).size + 1}",
            fullName = normalizedName,
            phone = normalizedPhone,
            address = normalizedAddress,
        )
    }

    private fun persist(context: Context, addresses: List<SavedAddress>) {
        val arr = JSONArray()
        addresses.forEach { address ->
            arr.put(
                JSONObject().apply {
                    put("id", address.id)
                    put("title", address.title)
                    put("fullName", address.fullName)
                    put("phone", address.phone)
                    put("address", address.address)
                }
            )
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ADDRESSES, arr.toString())
            .apply()
    }
}
