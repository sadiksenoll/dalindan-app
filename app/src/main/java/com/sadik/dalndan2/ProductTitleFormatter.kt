package com.sadik.dalndan2

object ProductTitleFormatter {
    fun forCustomer(title: String): String {
        return title.replace(Regex("\\s*\\([^)]*\\)\\s*$"), "").trim()
    }
}
