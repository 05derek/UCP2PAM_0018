package com.example.ternakku.utils

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    // Menghilangkan .00 di belakang
    val formatted = format.format(amount)
    return formatted.replace(",00", "")
}