package kz.baibusin.shoppinglist.ui.util

import kz.baibusin.shoppinglist.data.model.AppCurrency
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ruLocale: Locale = Locale.forLanguageTag("ru")

/** 1250.5 → «1 250,5 ₸» */
fun formatMoney(amount: Double, currency: AppCurrency): String {
    val format = NumberFormat.getNumberInstance(ruLocale).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 2
    }
    return "${format.format(amount)} ${currency.symbol}"
}

/** Число для поля ввода: 450.0 → «450», 99.9 → «99.9». */
fun formatPlainNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

/** 1733212800000 → «03.12.2026 14:30» */
fun formatDateTime(timeMillis: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", ruLocale).format(Date(timeMillis))
