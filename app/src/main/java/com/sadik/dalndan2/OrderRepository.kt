package com.sadik.dalndan2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class OrderItem(
    val title: String,
    val unit: String,
    val quantity: Double,
    val unitPrice: Double,
)

enum class OrderStatus(val code: String, val label: String, val step: Int) {
    PLACED(code = "placed", label = "Sipariş Verildi", step = 0),
    APPROVED(code = "approved", label = "Onaylandı", step = 1),
    PREPARING(code = "preparing", label = "Hazırlanıyor", step = 2),
    ON_THE_WAY(code = "on_the_way", label = "Yolda", step = 3),
    DISPATCHED(code = "dispatched", label = "Yola Çıktı", step = 4),
    DELIVERED(code = "delivered", label = "Teslim Alındı", step = 5),
    CANCELLED(code = "cancelled", label = "İptal Edildi", step = 0),
    ;

    companion object {
        fun fromCode(code: String?): OrderStatus {
            return entries.firstOrNull { it.code == code } ?: PLACED
        }
    }
}

data class Order(
    val createdAtMillis: Long,
    val fullName: String,
    val phone: String,
    val address: String,
    val note: String,
    val totalPrice: Double,
    val cityName: String,
    val statusCode: String,
    val items: List<OrderItem>,
) {
    val status: OrderStatus
        get() = OrderStatus.fromCode(statusCode)
}

object OrderRepository {
    private const val PREFS_NAME = "orders_prefs"
    private const val KEY_ORDERS = "orders"

    fun saveOrder(
        context: Context,
        fullName: String,
        phone: String,
        address: String,
        note: String,
    ) {
        val cart = CartRepository.getItems(context)
        val items = cart.map {
            OrderItem(
                title = it.title,
                unit = it.unit,
                quantity = it.quantity,
                unitPrice = it.unitPrice,
            )
        }

        val total = cart.sumOf { it.unitPrice * it.quantity }
        val cityName = CartRepository.getLockedCityName(context).orEmpty()
        val order = Order(
            createdAtMillis = System.currentTimeMillis(),
            fullName = fullName,
            phone = phone,
            address = address,
            note = note,
            totalPrice = total,
            cityName = cityName,
            statusCode = OrderStatus.PLACED.code,
            items = items,
        )

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existingRaw = prefs.getString(KEY_ORDERS, null)

        val arr = if (existingRaw.isNullOrBlank()) JSONArray() else runCatching { JSONArray(existingRaw) }.getOrElse { JSONArray() }
        arr.put(0, toJson(order))

        prefs.edit().putString(KEY_ORDERS, arr.toString()).apply()
    }

    fun updateOrderStatus(
        context: Context,
        createdAtMillis: Long,
        status: OrderStatus,
    ): Boolean {
        val orders = getOrders(context)
        val index = orders.indexOfFirst { it.createdAtMillis == createdAtMillis }
        if (index < 0) return false

        val updated = orders.toMutableList()
        updated[index] = updated[index].copy(statusCode = status.code)
        persistOrders(context, updated)
        return true
    }

    fun getOrders(context: Context): List<Order> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_ORDERS, null) ?: return emptyList()

        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val list = mutableListOf<Order>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            fromJson(obj)?.let { list.add(it) }
        }
        return list
    }

    private fun persistOrders(context: Context, orders: List<Order>) {
        val arr = JSONArray()
        orders.forEach { arr.put(toJson(it)) }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ORDERS, arr.toString())
            .apply()
    }

    private fun toJson(order: Order): JSONObject {
        val obj = JSONObject()
        obj.put("createdAtMillis", order.createdAtMillis)
        obj.put("fullName", order.fullName)
        obj.put("phone", order.phone)
        obj.put("address", order.address)
        obj.put("note", order.note)
        obj.put("totalPrice", order.totalPrice)
        obj.put("cityName", order.cityName)
        obj.put("statusCode", order.statusCode)

        val itemsArr = JSONArray()
        order.items.forEach { item ->
            val itObj = JSONObject()
            itObj.put("title", item.title)
            itObj.put("unit", item.unit)
            itObj.put("quantity", item.quantity)
            itObj.put("unitPrice", item.unitPrice)
            itemsArr.put(itObj)
        }
        obj.put("items", itemsArr)
        return obj
    }

    private fun fromJson(obj: JSONObject): Order? {
        val itemsArr = obj.optJSONArray("items") ?: JSONArray()
        val items = mutableListOf<OrderItem>()
        for (i in 0 until itemsArr.length()) {
            val itObj = itemsArr.optJSONObject(i) ?: continue
            items.add(
                OrderItem(
                    title = itObj.optString("title"),
                    unit = itObj.optString("unit"),
                    quantity = itObj.optDouble("quantity"),
                    unitPrice = itObj.optDouble("unitPrice"),
                )
            )
        }

        val createdAtMillis = obj.optLong("createdAtMillis")
        val statusCode = obj.optString("statusCode").takeIf { it.isNotBlank() }
            ?: legacyStatusFor(createdAtMillis).code

        return Order(
            createdAtMillis = createdAtMillis,
            fullName = obj.optString("fullName"),
            phone = obj.optString("phone"),
            address = obj.optString("address"),
            note = obj.optString("note"),
            totalPrice = obj.optDouble("totalPrice"),
            cityName = obj.optString("cityName"),
            statusCode = statusCode,
            items = items,
        )
    }

    private fun legacyStatusFor(createdAtMillis: Long): OrderStatus {
        val elapsedMinutes = ((System.currentTimeMillis() - createdAtMillis) / 60_000L).coerceAtLeast(0L)
        return when {
            elapsedMinutes < 2L -> OrderStatus.PLACED
            elapsedMinutes < 5L -> OrderStatus.APPROVED
            elapsedMinutes < 10L -> OrderStatus.PREPARING
            else -> OrderStatus.ON_THE_WAY
        }
    }
}
