package com.wendel.pedidos.core.common.format

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

object Format {

    // Abancay, Perú: precios en soles (PEN) con 2 decimales.
    private val penFormat: NumberFormat by lazy {
        NumberFormat.getNumberInstance(Locale("es", "PE")).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }

    private val intFormat: NumberFormat by lazy {
        NumberFormat.getIntegerInstance(Locale("es", "PE"))
    }

    fun price(value: Double): String = "S/ " + penFormat.format(value)

    fun deliveryFee(fee: Double): String =
        if (isFreeFee(fee)) "Gratis" else price(fee)

    fun isFreeFee(fee: Double): Boolean = fee <= 0.0

    fun distance(km: Double): String = "%.1f km".format(Locale.US, km)

    fun deliveryTime(minMinutes: Int, maxMinutes: Int): String = "$minMinutes-$maxMinutes min"

    fun quantity(value: Int): String = intFormat.format(value)
}
