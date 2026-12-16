package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.PI
import kotlin.math.E
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed class EvalResult {
    data class Success(val value: Double, val formatted: String, val raw: String) : EvalResult()
    data class Error(val errorType: CalcErrorType) : EvalResult()
}

enum class CalcErrorType {
    DIVIDE_BY_ZERO,
    DOMAIN_ERROR,
    SYNTAX_ERROR,
    OVERFLOW
}

object CalculatorEngine {

    private val functionTokens = listOf(
        "sin⁻¹(",
        "cos⁻¹(",
        "tan⁻¹(",
        "sin(",
        "cos(",
        "tan(",
        "log(",
        "abs(",
        "ln(",
        "e^(",
        "√("
    )

    private val binaryOperators = setOf('+', '−', '-', '×', '*', '÷', '/', '^')

    fun evaluate(expression: String, isRadMode: Boolean): EvalResult {
        val cleaned = prepareForEvaluation(expression)
        if (cleaned.isBlank()) {
            return EvalResult.Error(CalcErrorType.SYNTAX_ERROR)
        }
        return try {
            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return EvalResult.Error(CalcErrorType.SYNTAX_ERROR)
            val expanded = insertImplicitMultiplication(tokens)
            val parser = Parser(expanded, isRadMode)
            val rawValue = parser.parseExpression()
            if (parser.hasMore()) {
                return EvalResult.Error(CalcErrorType.SYNTAX_ERROR)
            }
            if (rawValue.isNaN()) {
                return EvalResult.Error(CalcErrorType.DOMAIN_ERROR)
            }
            if (rawValue.isInfinite()) {
                return EvalResult.Error(CalcErrorType.OVERFLOW)
            }
            val snapped = snapAndRound(rawValue)
            val rawStr = formatRawNumber(snapped)
            val formattedStr = formatDisplayNumber(rawStr)
            EvalResult.Success(value = snapped, formatted = formattedStr, raw = rawStr)
        } catch (e: DivideByZeroException) {
            EvalResult.Error(CalcErrorType.DIVIDE_BY_ZERO)
        } catch (e: DomainException) {
            EvalResult.Error(CalcErrorType.DOMAIN_ERROR)
        } catch (e: OverflowException) {
            EvalResult.Error(CalcErrorType.OVERFLOW)
        } catch (e: Exception) {
            EvalResult.Error(CalcErrorType.SYNTAX_ERROR)
        }
    }

    fun evaluateLivePreview(expression: String, isRadMode: Boolean): String? {
        if (expression.isBlank()) return null
        val prepared = prepareForEvaluation(expression)
        if (prepared.isBlank()) return null
        // Avoid showing preview for a bare single number without operators/functions/constants
        val isPlainNumber = prepared.all { it.isDigit() || it == '.' }
        if (isPlainNumber) return null

        return when (val result = evaluate(prepared, isRadMode)) {
            is EvalResult.Success -> result.formatted
            is EvalResult.Error -> null
        }
    }

    fun prepareForEvaluation(expression: String): String {
        var s = expression.trim()
        while (s.isNotEmpty() && (s.last() in binaryOperators || s.last() == '.')) {
            if (s.last() == '.' && s.length >= 2 && s[s.length - 2].isDigit()) {
                break
            }
            s = s.dropLast(1)
        }
        if (s.isEmpty()) return ""
        val openCount = s.count { it == '(' } - s.count { it == ')' }
        if (openCount > 0) {
            s += ")".repeat(openCount)
        }
        return s
    }

    fun appendDigit(expr: String, digit: Char, justEvaluated: Boolean): String {
        val base = if (justEvaluated) "" else expr
        // Prevent multiple leading zeros like 00
        if (base == "0" && digit == '0') return base
        if (base == "0" && digit != '0') return digit.toString()
        // Check if current trailing segment is just "0" after an operator or '('
        if (base.length >= 2 && base.last() == '0' && !base[base.length - 2].isDigit() && base[base.length - 2] != '.') {
            return if (digit == '0') base else base.dropLast(1) + digit
        }
        return base + digit
    }

    fun appendDecimal(expr: String, justEvaluated: Boolean): String {
        val base = if (justEvaluated) "" else expr
        val trailingNumber = getTrailingNumberSegment(base)
        if (trailingNumber.contains('.')) return base
        return if (trailingNumber.isEmpty()) {
            base + "0."
        } else {
            base + "."
        }
    }

    fun appendOperator(expr: String, op: Char, justEvaluated: Boolean): String {
        val displayOp = when (op) {
            '-' -> '−'
            '*' -> '×'
            '/' -> '÷'
            else -> op
        }
        if (expr.isEmpty()) {
            return if (displayOp == '−') "−" else ""
        }
        if (justEvaluated) {
            return expr + displayOp
        }
        val last = expr.last()
        return when {
            last in binaryOperators -> {
                if (expr.length == 1 && expr[0] == '−' && displayOp != '−') {
                    expr
                } else if (expr.length >= 2 && expr[expr.length - 2] == '(' && last == '−' && displayOp != '−') {
                    expr
                } else {
                    expr.dropLast(1) + displayOp
                }
            }
            last == '(' -> {
                if (displayOp == '−') expr + '−' else expr
            }
            else -> expr + displayOp
        }
    }

    fun appendPercent(expr: String): String {
        if (expr.isEmpty()) return ""
        val last = expr.last()
        if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!') {
            return "$expr%"
        }
        return expr
    }

    fun appendFactorial(expr: String): String {
        if (expr.isEmpty()) return ""
        val last = expr.last()
        if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
            return "$expr!"
        }
        return expr
    }

    fun appendSquare(expr: String): String {
        if (expr.isEmpty()) return ""
        val last = expr.last()
        if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '%') {
            return "$expr^2"
        }
        return expr
    }

    fun appendParenthesis(expr: String, justEvaluated: Boolean): String {
        val base = if (justEvaluated) "" else expr
        val openCount = base.count { it == '(' } - base.count { it == ')' }
        if (base.isEmpty()) return "("
        val last = base.last()
        return if (openCount > 0 && (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!' || last == '%')) {
            "$base)"
        } else {
            "$base("
        }
    }

    fun appendToken(expr: String, token: String, justEvaluated: Boolean): String {
        val base = if (justEvaluated) "" else expr
        return base + token
    }

    fun toggleSign(expr: String, justEvaluated: Boolean): String {
        if (expr.isEmpty()) return "(−"
        // If justEvaluated and single number
        if (expr.startsWith("−") && expr.drop(1).all { it.isDigit() || it == '.' }) {
            return expr.drop(1)
        }
        // Check if expression ends with (−<number>)
        val wrappedRegex = Regex("""\(−(\d*\.?\d+)\)$""")
        val wrappedMatch = wrappedRegex.find(expr)
        if (wrappedMatch != null) {
            val numberPart = wrappedMatch.groupValues[1]
            return expr.removeRange(wrappedMatch.range) + numberPart
        }
        // Check if expression ends with (−<number> (unclosed)
        val openNegRegex = Regex("""\(−(\d*\.?\d*)$""")
        val openNegMatch = openNegRegex.find(expr)
        if (openNegMatch != null) {
            val numberPart = openNegMatch.groupValues[1]
            return expr.removeRange(openNegMatch.range) + numberPart
        }
        // Check if expression ends with a plain number
        val numRegex = Regex("""(\d*\.?\d+)$""")
        val numMatch = numRegex.find(expr)
        if (numMatch != null) {
            val numberPart = numMatch.groupValues[1]
            return expr.removeRange(numMatch.range) + "(−" + numberPart
        }
        val last = expr.last()
        return if (last in binaryOperators || last == '(') {
            "$expr(−"
        } else if (justEvaluated) {
            "(−$expr"
        } else {
            expr
        }
    }

    fun backspace(expr: String): String {
        if (expr.isEmpty()) return ""
        for (token in functionTokens) {
            if (expr.endsWith(token)) {
                return expr.dropLast(token.length)
            }
        }
        if (expr.endsWith("(−")) {
            return expr.dropLast(2)
        }
        return expr.dropLast(1)
    }

    private fun getTrailingNumberSegment(expr: String): String {
        var i = expr.length - 1
        while (i >= 0 && (expr[i].isDigit() || expr[i] == '.')) {
            i--
        }
        return expr.substring(i + 1)
    }

    fun formatDisplayNumber(rawNumber: String): String {
        if (rawNumber.isEmpty()) return ""
        if (rawNumber.contains('E') || rawNumber.contains('e')) {
            return rawNumber.replace('E', 'e')
        }
        val isNegative = rawNumber.startsWith("−") || rawNumber.startsWith("-")
        val unsigned = if (isNegative) rawNumber.drop(1) else rawNumber
        val parts = unsigned.split('.', limit = 2)
        val intPart = parts[0]
        val formattedInt = if (intPart.isEmpty()) "" else addThousandsCommas(intPart)
        val sign = if (isNegative) "−" else ""
        return if (parts.size == 2) {
            "$sign$formattedInt.${parts[1]}"
        } else {
            "$sign$formattedInt"
        }
    }

    fun stripCommas(text: String): String = text.replace(",", "")

    fun addThousandsCommas(digits: String): String {
        if (digits.length <= 3) return digits
        val sb = StringBuilder()
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            sb.append(digits[i])
            count++
            if (count % 3 == 0 && i > 0) {
                sb.append(',')
            }
        }
        return sb.reverse().toString()
    }

    private fun snapAndRound(value: Double): Double {
        if (abs(value) < 1e-15) return 0.0
        val absVal = abs(value)
        if (absVal >= 1e12 || absVal < 1e-9) {
            return value
        }
        return BigDecimal.valueOf(value)
            .setScale(12, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toDouble()
            .let { if (it == -0.0) 0.0 else it }
    }

    fun formatRawNumber(value: Double): String {
        if (value == 0.0) return "0"
        val absVal = abs(value)
        val prefix = if (value < 0) "−" else ""
        val positiveVal = absVal
        return if (positiveVal >= 1e12 || positiveVal < 1e-9) {
            val df = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))
            val formatted = df.format(positiveVal)
            prefix + formatted
        } else {
            val bd = BigDecimal.valueOf(positiveVal)
                .setScale(12, RoundingMode.HALF_UP)
                .stripTrailingZeros()
            val plain = bd.toPlainString()
            prefix + plain
        }
    }

    // --- Tokenizer & Recursive-Descent Parser ---

    private sealed class Token {
        data class Number(val value: Double) : Token()
        data class Constant(val symbol: Char) : Token()
        data class Function(val name: String) : Token()
        data class Operator(val symbol: Char) : Token()
        data class Postfix(val symbol: Char) : Token()
        data object LeftParen : Token()
        data object RightParen : Token()
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            when {
                ch.isWhitespace() -> i++
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var dotCount = 0
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) {
                        if (input[i] == '.') dotCount++
                        if (dotCount > 1) throw IllegalArgumentException("Invalid number")
                        i++
                    }
                    // Support scientific notation inside pasted/chained numbers e.g. 1.5e10 or 1.5e-4
                    if (i < input.length && (input[i] == 'e' || input[i] == 'E')) {
                        val nextIdx = i + 1
                        if (nextIdx < input.length && (input[nextIdx].isDigit() || input[nextIdx] == '+' || input[nextIdx] == '-' || input[nextIdx] == '−')) {
                            val expStart = i
                            i++
                            if (input[i] == '+' || input[i] == '-' || input[i] == '−') i++
                            if (i < input.length && input[i].isDigit()) {
                                while (i < input.length && input[i].isDigit()) i++
                            } else {
                                i = expStart
                            }
                        }
                    }
                    val numStr = input.substring(start, i).replace('−', '-')
                    val num = numStr.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid number: $numStr")
                    tokens.add(Token.Number(num))
                }
                ch == 'π' -> {
                    tokens.add(Token.Constant('π'))
                    i++
                }
                ch == 'e' -> {
                    if (i + 1 < input.length && input[i + 1] == '^') {
                        tokens.add(Token.Constant('e'))
                        i++
                    } else {
                        tokens.add(Token.Constant('e'))
                        i++
                    }
                }
                ch == '√' -> {
                    tokens.add(Token.Function("sqrt"))
                    i++
                    if (i < input.length && input[i] == '(') {
                        tokens.add(Token.LeftParen)
                        i++
                    }
                }
                ch == '(' -> {
                    tokens.add(Token.LeftParen)
                    i++
                }
                ch == ')' -> {
                    tokens.add(Token.RightParen)
                    i++
                }
                ch == '%' || ch == '!' -> {
                    tokens.add(Token.Postfix(ch))
                    i++
                }
                ch in binaryOperators -> {
                    val normalized = when (ch) {
                        '-' -> '−'
                        '*' -> '×'
                        '/' -> '÷'
                        else -> ch
                    }
                    tokens.add(Token.Operator(normalized))
                    i++
                }
                else -> {
                    val remaining = input.substring(i)
                    val matchedFunc = when {
                        remaining.startsWith("sin⁻¹(") -> "asin" to 6
                        remaining.startsWith("cos⁻¹(") -> "acos" to 6
                        remaining.startsWith("tan⁻¹(") -> "atan" to 6
                        remaining.startsWith("asin(") -> "asin" to 5
                        remaining.startsWith("acos(") -> "acos" to 5
                        remaining.startsWith("atan(") -> "atan" to 5
                        remaining.startsWith("sin(") -> "sin" to 4
                        remaining.startsWith("cos(") -> "cos" to 4
                        remaining.startsWith("tan(") -> "tan" to 4
                        remaining.startsWith("log(") -> "log" to 4
                        remaining.startsWith("abs(") -> "abs" to 4
                        remaining.startsWith("ln(") -> "ln" to 3
                        else -> null
                    }
                    if (matchedFunc != null) {
                        tokens.add(Token.Function(matchedFunc.first))
                        tokens.add(Token.LeftParen)
                        i += matchedFunc.second
                    } else {
                        throw IllegalArgumentException("Unexpected character: $ch")
                    }
                }
            }
        }
        return tokens
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.isEmpty()) return tokens
        val result = mutableListOf<Token>()
        for (idx in tokens.indices) {
            val curr = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevIsValueEnd = prev is Token.Number ||
                    prev is Token.Constant ||
                    prev is Token.RightParen ||
                    prev is Token.Postfix
                val currIsValueStart = curr is Token.LeftParen ||
                    curr is Token.Function ||
                    curr is Token.Constant
                val currIsNumAfterNonNum = curr is Token.Number &&
                    (prev is Token.Constant || prev is Token.RightParen || prev is Token.Postfix)

                if ((prevIsValueEnd && currIsValueStart) || currIsNumAfterNonNum) {
                    result.add(Token.Operator('×'))
                }
            }
            result.add(curr)
        }
        return result
    }

    private class DivideByZeroException : RuntimeException()
    private class DomainException : RuntimeException()
    private class OverflowException : RuntimeException()

    private class Parser(
        private val tokens: List<Token>,
        private val isRadMode: Boolean
    ) {
        private var pos = 0

        fun hasMore(): Boolean = pos < tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val next = peek()
                if (next is Token.Operator && (next.symbol == '+' || next.symbol == '−')) {
                    consume()
                    val right = parseTerm()
                    left = if (next.symbol == '+') left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val next = peek()
                if (next is Token.Operator && (next.symbol == '×' || next.symbol == '÷')) {
                    consume()
                    val right = parseUnary()
                    if (next.symbol == '×') {
                        left *= right
                    } else {
                        if (abs(right) < 1e-18) throw DivideByZeroException()
                        left /= right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val next = peek()
            if (next is Token.Operator && (next.symbol == '−' || next.symbol == '+')) {
                consume()
                val operand = parseUnary()
                return if (next.symbol == '−') -operand else operand
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val next = peek()
            if (next is Token.Operator && next.symbol == '^') {
                consume()
                val exponent = parseUnary()
                val result = base.pow(exponent)
                if (result.isNaN()) throw DomainException()
                if (result.isInfinite()) throw OverflowException()
                return result
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                val next = peek()
                if (next is Token.Postfix) {
                    consume()
                    value = when (next.symbol) {
                        '%' -> value / 100.0
                        '!' -> factorial(value)
                        else -> value
                    }
                } else {
                    break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw IllegalArgumentException("Unexpected end of expression")
            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                is Token.Constant -> {
                    consume()
                    when (token.symbol) {
                        'π' -> PI
                        'e' -> E
                        else -> throw IllegalArgumentException("Unknown constant")
                    }
                }
                is Token.Function -> {
                    consume()
                    val lp = peek()
                    val arg = if (lp is Token.LeftParen) {
                        consume()
                        val v = parseExpression()
                        val rp = peek()
                        if (rp !is Token.RightParen) throw IllegalArgumentException("Missing ')'")
                        consume()
                        v
                    } else {
                        parseUnary()
                    }
                    applyFunction(token.name, arg)
                }
                is Token.LeftParen -> {
                    consume()
                    val v = parseExpression()
                    val rp = peek()
                    if (rp !is Token.RightParen) throw IllegalArgumentException("Missing ')'")
                    consume()
                    v
                }
                else -> throw IllegalArgumentException("Unexpected token: $token")
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> {
                    val rad = if (isRadMode) arg else Math.toRadians(arg)
                    val res = sin(rad)
                    if (abs(res) < 1e-15) 0.0 else res
                }
                "cos" -> {
                    val rad = if (isRadMode) arg else Math.toRadians(arg)
                    val res = cos(rad)
                    if (abs(res) < 1e-15) 0.0 else res
                }
                "tan" -> {
                    val rad = if (isRadMode) arg else Math.toRadians(arg)
                    val c = cos(rad)
                    if (abs(c) < 1e-12) throw DomainException()
                    val res = tan(rad)
                    if (abs(res) < 1e-15) 0.0 else res
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw DomainException()
                    val rad = asin(arg)
                    val res = if (isRadMode) rad else Math.toDegrees(rad)
                    if (abs(res) < 1e-15) 0.0 else res
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw DomainException()
                    val rad = acos(arg)
                    val res = if (isRadMode) rad else Math.toDegrees(rad)
                    if (abs(res) < 1e-15) 0.0 else res
                }
                "atan" -> {
                    val rad = atan(arg)
                    val res = if (isRadMode) rad else Math.toDegrees(rad)
                    if (abs(res) < 1e-15) 0.0 else res
                }
                "ln" -> {
                    if (arg <= 0.0) throw DomainException()
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw DomainException()
                    log10(arg)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw DomainException()
                    sqrt(arg)
                }
                "abs" -> abs(arg)
                "exp" -> exp(arg)
                else -> throw IllegalArgumentException("Unknown function: $name")
            }
        }

        private fun factorial(n: Double): Double {
            if (n < 0.0 || n > 170.0 || abs(n - kotlin.math.round(n)) > 1e-9) {
                throw DomainException()
            }
            val intN = kotlin.math.round(n).toInt()
            var acc = 1.0
            for (i in 2..intN) {
                acc *= i
            }
            if (acc.isInfinite()) throw OverflowException()
            return acc
        }
    }
}
