package com.example

import com.example.domain.CalcErrorType
import com.example.domain.CalculatorEngine
import com.example.domain.DiscountCalculator
import com.example.domain.EmiCalculator
import com.example.domain.EvalResult
import com.example.domain.UnitCategory
import com.example.domain.UnitConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    @Test
    fun `basic arithmetic and floating point rounding`() {
        val res = CalculatorEngine.evaluate("0.1+0.2", isRadMode = false)
        assertTrue(res is EvalResult.Success)
        assertEquals("0.3", (res as EvalResult.Success).raw)
    }

    @Test
    fun `implicit multiplication expressions`() {
        val r1 = CalculatorEngine.evaluate("2π", isRadMode = true) as EvalResult.Success
        assertEquals(2 * Math.PI, r1.value, 1e-9)

        val r2 = CalculatorEngine.evaluate("3(4+5)", isRadMode = false) as EvalResult.Success
        assertEquals("27", r2.raw)

        val r3 = CalculatorEngine.evaluate("(2)(3)", isRadMode = false) as EvalResult.Success
        assertEquals("6", r3.raw)

        val r4 = CalculatorEngine.evaluate("2sin(30)", isRadMode = false) as EvalResult.Success
        assertEquals("1", r4.raw)
    }

    @Test
    fun `trig zero snapping and tan90 domain error`() {
        val sin180 = CalculatorEngine.evaluate("sin(180)", isRadMode = false) as EvalResult.Success
        assertEquals("0", sin180.raw)

        val cos90 = CalculatorEngine.evaluate("cos(90)", isRadMode = false) as EvalResult.Success
        assertEquals("0", cos90.raw)

        val tan90 = CalculatorEngine.evaluate("tan(90)", isRadMode = false)
        assertTrue(tan90 is EvalResult.Error)
        assertEquals(CalcErrorType.DOMAIN_ERROR, (tan90 as EvalResult.Error).errorType)
    }

    @Test
    fun `inverse trig and logarithms and factorial`() {
        val asinHalf = CalculatorEngine.evaluate("sin⁻¹(0.5)", isRadMode = false) as EvalResult.Success
        assertEquals(30.0, asinHalf.value, 1e-9)

        val log100 = CalculatorEngine.evaluate("log(100)", isRadMode = false) as EvalResult.Success
        assertEquals("2", log100.raw)

        val fact5 = CalculatorEngine.evaluate("5!", isRadMode = false) as EvalResult.Success
        assertEquals("120", fact5.raw)

        val badFact = CalculatorEngine.evaluate("(−1)!", isRadMode = false)
        assertTrue(badFact is EvalResult.Error)
    }

    @Test
    fun `division by zero returns divide by zero error`() {
        val res = CalculatorEngine.evaluate("42÷0", isRadMode = false)
        assertTrue(res is EvalResult.Error)
        assertEquals(CalcErrorType.DIVIDE_BY_ZERO, (res as EvalResult.Error).errorType)
    }

    @Test
    fun `smart editing guardrails`() {
        assertEquals("5×", CalculatorEngine.appendOperator("5+", '×', false))
        assertEquals("sin(30)", CalculatorEngine.appendParenthesis("sin(30", false))
        assertEquals("5+(−12", CalculatorEngine.toggleSign("5+12", false))
        assertEquals("5+12", CalculatorEngine.toggleSign("5+(−12", false))
        assertEquals("5+12", CalculatorEngine.toggleSign("5+(−12)", false))
        assertEquals("5+", CalculatorEngine.backspace("5+sin("))
        assertEquals("5+0.", CalculatorEngine.appendDecimal("5+", false))
    }

    @Test
    fun `unit converter emi and discount calculators`() {
        val tempUnits = UnitConverter.unitsFor(UnitCategory.TEMPERATURE)
        val c = tempUnits.first { it.id == "c" }
        val f = tempUnits.first { it.id == "f" }
        assertEquals(212.0, UnitConverter.convert(100.0, UnitCategory.TEMPERATURE, c, f), 1e-9)

        val emi = EmiCalculator.calculate(500_000.0, 8.5, 5.0, isYears = true)
        assertNotNull(emi)
        assertEquals(10_258L, emi!!.roundedMonthlyEmi)

        val disc = DiscountCalculator.calculate(1200.0, 25.0)
        assertNotNull(disc)
        assertEquals(900.0, disc!!.finalPrice, 1e-9)
        assertEquals(300.0, disc.savedAmount, 1e-9)
    }
}
