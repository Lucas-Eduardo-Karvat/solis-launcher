package com.lucas.solis.feature.launcher

import androidx.compose.runtime.Immutable
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

/**
 * Result of evaluating a quick arithmetic expression inside Universal Search.
 */
@Immutable
data class CalculatorResult(
    val expression: String,
    val formattedValue: String,
)

/**
 * Safe, zero-dependency recursive-descent arithmetic evaluator for Universal Search.
 *
 * Supported syntax:
 * - Binary operators: `+`, `-`, `*`, `/`, `×`, `÷`, `%` (and `x`/`X` when strictly between operands)
 * - Postfix percentage on operands (e.g., `200 * 15%` -> `30`, `50%` -> `0.5`)
 * - Parentheses `(...)`, unary `+`/`-`, and both `.` and `,` decimal separators
 * - Rejects standalone numbers with no operator (e.g., `"2048"`) so app search stays clean.
 */
internal object CalculatorEvaluator {

    private val MULTIPLY_X_REGEX = Regex("(?<=[0-9)])\\s*[xX]\\s*(?=[0-9(+-])")

    fun evaluate(rawQuery: String): CalculatorResult? {
        val trimmed = rawQuery.trim()
        if (trimmed.length < 3 || trimmed.length > 80) return null

        // Convert 'x'/'X' only when strictly between numeric operands so "xbox" is never parsed
        val normalized = trimmed
            .replace(MULTIPLY_X_REGEX, "*")
            .replace('×', '*')
            .replace('÷', '/')
            .replace(',', '.')

        var hasDigit = false
        var hasOperator = false
        for (ch in normalized) {
            when {
                ch in '0'..'9' -> hasDigit = true
                ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '%' -> hasOperator = true
                ch == '(' || ch == ')' || ch == '.' || ch.isWhitespace() -> Unit
                else -> return null
            }
        }
        if (!hasDigit || !hasOperator) return null

        val parser = Parser(normalized)
        val value = parser.parseExpression() ?: return null
        if (!parser.isAtEnd() || !parser.usedBinaryOrPercentOp) return null
        if (value.isNaN() || value.isInfinite()) return null

        return CalculatorResult(
            expression = trimmed,
            formattedValue = formatResult(value),
        )
    }

    private fun formatResult(value: Double): String {
        val cleanValue = if (abs(value) < 1e-12) 0.0 else value
        val bd = BigDecimal.valueOf(cleanValue)
            .setScale(6, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return if (bd.scale() <= 0) {
            bd.toBigInteger().toString()
        } else {
            bd.toPlainString()
        }
    }

    private class Parser(private val input: String) {
        private var pos = 0
        var usedBinaryOrPercentOp: Boolean = false
            private set

        fun isAtEnd(): Boolean {
            skipWhitespace()
            return pos >= input.length
        }

        fun parseExpression(): Double? {
            var left = parseTerm() ?: return null
            while (true) {
                skipWhitespace()
                val op = peek()
                if (op == '+' || op == '-') {
                    pos++
                    usedBinaryOrPercentOp = true
                    val right = parseTerm() ?: return null
                    left = if (op == '+') left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double? {
            var left = parseUnary() ?: return null
            while (true) {
                skipWhitespace()
                val op = peek()
                if (op == '*' || op == '/' || op == '%') {
                    pos++
                    usedBinaryOrPercentOp = true
                    val right = parseUnary() ?: return null
                    left = when (op) {
                        '*' -> left * right
                        '/' -> {
                            if (abs(right) < 1e-15) return null
                            left / right
                        }
                        '%' -> {
                            if (abs(right) < 1e-15) return null
                            left % right
                        }
                        else -> return null
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double? {
            skipWhitespace()
            val ch = peek()
            return when (ch) {
                '+' -> {
                    pos++
                    parseUnary()
                }
                '-' -> {
                    pos++
                    val v = parseUnary() ?: return null
                    -v
                }
                else -> parsePrimary()
            }
        }

        private fun parsePrimary(): Double? {
            skipWhitespace()
            val ch = peek() ?: return null
            var value = if (ch == '(') {
                pos++
                val inner = parseExpression() ?: return null
                skipWhitespace()
                if (peek() != ')') return null
                pos++
                inner
            } else {
                parseNumber() ?: return null
            }

            // Support postfix percentage (e.g., 200 * 15% -> 200 * 0.15 = 30)
            skipWhitespace()
            if (peek() == '%') {
                // Only treat '%' as postfix if not followed by a number or '('
                val saved = pos
                pos++
                skipWhitespace()
                val next = peek()
                if (next == null || next == '+' || next == '-' || next == '*' || next == '/' || next == ')') {
                    usedBinaryOrPercentOp = true
                    value /= 100.0
                } else {
                    pos = saved
                }
            }
            return value
        }

        private fun parseNumber(): Double? {
            skipWhitespace()
            val start = pos
            var dotCount = 0
            while (pos < input.length) {
                val c = input[pos]
                if (c in '0'..'9') {
                    pos++
                } else if (c == '.') {
                    dotCount++
                    if (dotCount > 1) return null
                    pos++
                } else {
                    break
                }
            }
            if (pos == start) return null
            val token = input.substring(start, pos)
            if (token == ".") return null
            return token.toDoubleOrNull()
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) {
                pos++
            }
        }

        private fun peek(): Char? = if (pos < input.length) input[pos] else null
    }
}
