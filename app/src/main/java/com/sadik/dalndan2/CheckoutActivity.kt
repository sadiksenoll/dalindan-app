package com.sadik.dalndan2

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import java.util.Locale

class CheckoutActivity : ComponentActivity() {

    private val whatsappPhoneE164 = "905010266971"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        val inputFullName = findViewById<TextInputEditText>(R.id.inputFullName)
        val inputPhone = findViewById<TextInputEditText>(R.id.inputPhone)
        val inputAddress = findViewById<TextInputEditText>(R.id.inputAddress)
        val inputNote = findViewById<TextInputEditText>(R.id.inputNote)
        val btnSelectSavedAddress = findViewById<MaterialButton>(R.id.btnSelectSavedAddress)

        val savedAddresses = AddressBookRepository.getAddresses(this)
        savedAddresses.firstOrNull()?.let { lastAddress ->
            if (inputFullName.text.isNullOrBlank()) inputFullName.setText(lastAddress.fullName)
            if (inputPhone.text.isNullOrBlank()) inputPhone.setText(lastAddress.phone)
            if (inputAddress.text.isNullOrBlank()) inputAddress.setText(lastAddress.address)
        }

        btnSelectSavedAddress.setOnClickListener {
            val addresses = AddressBookRepository.getAddresses(this)
            if (addresses.isEmpty()) {
                Toast.makeText(this, "Kayıtlı adresin yok. Profilden ekleyebilirsin.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val labels = addresses.map { "${it.title} • ${it.fullName}" }.toTypedArray()
            MaterialAlertDialogBuilder(this)
                .setTitle("Kayıtlı Adres Seç")
                .setItems(labels) { _, which ->
                    val selected = addresses[which]
                    inputFullName.setText(selected.fullName)
                    inputPhone.setText(selected.phone)
                    inputAddress.setText(selected.address)
                }
                .setNegativeButton("Kapat", null)
                .show()
        }

        findViewById<MaterialButton>(R.id.btnConfirmOrder).setOnClickListener {
            val cartItems = CartRepository.getItems(this)
            val fullName = inputFullName.text?.toString()?.trim().orEmpty()
            val phone = inputPhone.text?.toString()?.trim().orEmpty()
            val address = inputAddress.text?.toString()?.trim().orEmpty()
            val note = inputNote.text?.toString()?.trim().orEmpty()

            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Sepetin boş", Toast.LENGTH_SHORT).show()
                finish()
                return@setOnClickListener
            }

            if (fullName.isBlank()) {
                Toast.makeText(this, "Ad Soyad zorunlu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phone.isBlank()) {
                Toast.makeText(this, "Telefon zorunlu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (address.isBlank()) {
                Toast.makeText(this, "Adres zorunlu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val message = buildWhatsappOrderMessage(
                fullName = fullName,
                phone = phone,
                address = address,
                note = note,
                cartItems = cartItems,
            )

            if (!openWhatsappChat(message)) {
                Toast.makeText(this, "WhatsApp açılamadı", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            OrderRepository.saveOrder(
                context = this,
                fullName = fullName,
                phone = phone,
                address = address,
                note = note
            )

            AddressBookRepository.ensureAddress(
                context = this,
                fullName = fullName,
                phone = phone,
                address = address,
            )

            CartRepository.clear(this)
            Toast.makeText(this, "Siparişin alındı!", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun buildWhatsappOrderMessage(
        fullName: String,
        phone: String,
        address: String,
        note: String,
        cartItems: List<CartItem>,
    ): String {
        val locale = Locale("tr", "TR")
        val itemLines = cartItems.joinToString(separator = "\n") { item ->
            val lineTotal = item.unitPrice * item.quantity
            val lineTotalText = String.format(locale, "%.2f ₺", lineTotal)
            "• ${item.title} - ${item.quantity} ${item.unit} (${lineTotalText})"
        }
        val grandTotal = cartItems.sumOf { it.unitPrice * it.quantity }
        val grandTotalText = String.format(locale, "%.2f ₺", grandTotal)
        val noteText = if (note.isBlank()) "Yok" else note

        return """
            Yeni Sipariş

            Müşteri: $fullName
            Telefon: $phone
            Adres: $address
            Not: $noteText

            Ürünler:
            $itemLines

            Toplam: $grandTotalText
        """.trimIndent()
    }

    private fun openWhatsappChat(message: String): Boolean {
        val encodedMessage = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$whatsappPhoneE164?text=$encodedMessage")

        val appIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.whatsapp")
        }

        return runCatching {
            startActivity(appIntent)
            true
        }.getOrElse {
            runCatching {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
                true
            }.getOrDefault(false)
        }
    }
}
