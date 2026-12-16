package com.example.domain

import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class UnitCategory(val labelEn: String, val labelHi: String) {
    LENGTH("Length", "लंबाई"),
    MASS("Mass", "द्रव्यमान"),
    AREA("Area", "क्षेत्रफल"),
    TEMPERATURE("Temp", "तापमान")
}

data class UnitItem(
    val id: String,
    val symbol: String,
    val nameEn: String,
    val nameHi: String,
    val toBaseFactor: Double = 1.0
)

object UnitConverter {
    private val lengthUnits = listOf(
        UnitItem("m", "m", "Meter", "मीटर", 1.0),
        UnitItem("km", "km", "Kilometer", "किलोमीटर", 1000.0),
        UnitItem("cm", "cm", "Centimeter", "सेंटीमीटर", 0.01),
        UnitItem("mm", "mm", "Millimeter", "मिलीमीटर", 0.001),
        UnitItem("mi", "mi", "Mile", "मील", 1609.344),
        UnitItem("ft", "ft", "Foot", "फुट", 0.3048),
        UnitItem("in", "in", "Inch", "इंच", 0.0254)
    )

    private val massUnits = listOf(
        UnitItem("kg", "kg", "Kilogram", "किलोग्राम", 1.0),
        UnitItem("g", "g", "Gram", "ग्राम", 0.001),
        UnitItem("mg", "mg", "Milligram", "मिलीग्राम", 0.000001),
        UnitItem("lb", "lb", "Pound", "पाउंड", 0.45359237),
        UnitItem("oz", "oz", "Ounce", "औंस", 0.028349523125)
    )

    private val areaUnits = listOf(
        UnitItem("m2", "m²", "Sq. Meter", "वर्ग मीटर", 1.0),
        UnitItem("km2", "km²", "Sq. Kilometer", "वर्ग किमी", 1_000_000.0),
        UnitItem("ft2", "ft²", "Sq. Foot", "वर्ग फुट", 0.09290304),
        UnitItem("acres", "Acres", "Acre", "एकड़", 4046.8564224),
        UnitItem("hectares", "Hectares", "Hectare", "हेक्टेयर", 10_000.0)
    )

    private val tempUnits = listOf(
        UnitItem("c", "°C", "Celsius", "सेल्सियस"),
        UnitItem("f", "°F", "Fahrenheit", "फारेनहाइट"),
        UnitItem("k", "K", "Kelvin", "केल्विन")
    )

    fun unitsFor(category: UnitCategory): List<UnitItem> = when (category) {
        UnitCategory.LENGTH -> lengthUnits
        UnitCategory.MASS -> massUnits
        UnitCategory.AREA -> areaUnits
        UnitCategory.TEMPERATURE -> tempUnits
    }

    fun convert(value: Double, category: UnitCategory, from: UnitItem, to: UnitItem): Double {
        if (from.id == to.id) return value
        return when (category) {
            UnitCategory.TEMPERATURE -> {
                val celsius = when (from.id) {
                    "c" -> value
                    "f" -> (value - 32.0) * 5.0 / 9.0
                    "k" -> value - 273.15
                    else -> value
                }
                when (to.id) {
                    "c" -> celsius
                    "f" -> (celsius * 9.0 / 5.0) + 32.0
                    "k" -> celsius + 273.15
                    else -> celsius
                }
            }
            else -> {
                val baseValue = value * from.toBaseFactor
                baseValue / to.toBaseFactor
            }
        }
    }
}

data class EmiResult(
    val monthlyEmi: Double,
    val totalInterest: Double,
    val totalPayable: Double,
    val principalAmount: Double,
    val months: Int
) {
    val roundedMonthlyEmi: Long get() = monthlyEmi.roundToLong()
    val principalFraction: Float
        get() = if (totalPayable > 0) (principalAmount / totalPayable).toFloat().coerceIn(0f, 1f) else 1f
}

object EmiCalculator {
    fun calculate(
        principal: Double,
        annualRatePercent: Double,
        tenureValue: Double,
        isYears: Boolean
    ): EmiResult? {
        if (principal <= 0.0 || annualRatePercent < 0.0 || tenureValue <= 0.0) return null
        val months = if (isYears) (tenureValue * 12.0).roundToInt() else tenureValue.roundToInt()
        if (months <= 0) return null

        val monthlyRate = annualRatePercent / 12.0 / 100.0
        val emi = if (monthlyRate == 0.0) {
            principal / months
        } else {
            val factor = (1.0 + monthlyRate).pow(months)
            if (factor.isInfinite() || factor <= 1.0) return null
            (principal * monthlyRate * factor) / (factor - 1.0)
        }
        val totalPayable = emi * months
        val totalInterest = (totalPayable - principal).coerceAtLeast(0.0)
        return EmiResult(
            monthlyEmi = emi,
            totalInterest = totalInterest,
            totalPayable = totalPayable,
            principalAmount = principal,
            months = months
        )
    }
}

data class DiscountResult(
    val finalPrice: Double,
    val savedAmount: Double
)

object DiscountCalculator {
    fun calculate(originalAmount: Double, discountPercent: Double): DiscountResult? {
        if (originalAmount < 0.0 || discountPercent < 0.0 || discountPercent > 100.0) return null
        val saved = originalAmount * (discountPercent / 100.0)
        val finalPrice = originalAmount - saved
        return DiscountResult(finalPrice = finalPrice, savedAmount = saved)
    }
}
