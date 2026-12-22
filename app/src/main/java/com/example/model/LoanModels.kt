package com.example.model

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

data class LoanRates(
  val fs: Double = 4.0,
  val training: Double = 3.0,
  val commission: Double = 0.526346,
) {
  companion object {
    val Default = LoanRates()
  }
}

data class LoanCalculationResult(
  val isValid: Boolean = false,
  val effectiveFsRate: Double = 0.0,
  val effectiveTrainingRate: Double = 0.0,
  val effectiveTotalDeductionRate: Double = 0.0,
  val fsDeduction: Double = 0.0,
  val trainingDeduction: Double = 0.0,
  val totalDeductions: Double = 0.0,
  val netAmount: Double = 0.0,
  val principalPart: Double = 0.0,
  val monthlyFee: Double = 0.0,
  val monthlyTotal: Double = 0.0,
  val totalFee: Double = 0.0,
  val totalRepayment: Double = 0.0,
)

object LoanCalculator {
  const val MIN_MONTHS = 12
  const val MAX_MONTHS = 40
  const val DEFAULT_PRINCIPAL_DIGITS = "10000000"
  const val MAX_PRINCIPAL_DIGITS = 15

  fun normalizeDigits(input: String): String {
    if (input.isEmpty()) return ""
    val sb = StringBuilder(input.length)
    for (ch in input) {
      when (ch) {
        in '\u0660'..'\u0669' -> sb.append(('0'.code + (ch.code - '\u0660'.code)).toChar())
        in '\u06F0'..'\u06F9' -> sb.append(('0'.code + (ch.code - '\u06F0'.code)).toChar())
        else -> sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun extractPrincipalDigits(input: String): String {
    val normalized = normalizeDigits(input)
    val digitsOnly = buildString {
      for (ch in normalized) {
        if (ch in '0'..'9') append(ch)
      }
    }
    return if (digitsOnly.length > MAX_PRINCIPAL_DIGITS) {
      digitsOnly.take(MAX_PRINCIPAL_DIGITS)
    } else {
      digitsOnly
    }
  }

  fun formatDottedInteger(digits: String): String {
    if (digits.isEmpty()) return ""
    val clean = extractPrincipalDigits(digits)
    if (clean.isEmpty()) return ""
    val sb = StringBuilder(clean.length + clean.length / 3)
    var count = 0
    for (i in clean.length - 1 downTo 0) {
      if (count > 0 && count % 3 == 0) {
        sb.append('.')
      }
      sb.append(clean[i])
      count++
    }
    return sb.reverse().toString()
  }

  fun parsePrincipal(digits: String): Double {
    val clean = extractPrincipalDigits(digits)
    if (clean.isEmpty()) return 0.0
    return clean.toDoubleOrNull() ?: 0.0
  }

  fun parseDecimalInput(input: String): Double? {
    val normalized = normalizeDigits(input).replace('\u066B', '.').replace(',', '.')
    val cleaned = buildString {
      for (ch in normalized) {
        if (ch in '0'..'9' || ch == '.') append(ch)
      }
    }
    if (cleaned.isEmpty() || cleaned == ".") return null
    val parsed = cleaned.toDoubleOrNull() ?: return null
    return if (parsed.isFinite() && parsed >= 0.0) parsed else null
  }

  fun calculate(
    principal: Double,
    months: Int,
    rates: LoanRates,
  ): LoanCalculationResult {
    if (!principal.isFinite() || principal <= 0.0 || months < 1) {
      return LoanCalculationResult(isValid = false)
    }
    val yearFactor = months.toDouble() / 12.0
    val effectiveFsRate = rates.fs * yearFactor
    val effectiveTrainingRate = rates.training * yearFactor
    val effectiveTotalDeductionRate = effectiveFsRate + effectiveTrainingRate

    val rawDeductions = principal * effectiveTotalDeductionRate / 100.0
    val totalDeductions = roundToNearest250(rawDeductions)
    val rawFs = principal * effectiveFsRate / 100.0
    val fs = roundToNearest250(rawFs)
    val training = (totalDeductions - fs).coerceAtLeast(0.0)
    val net = (principal - totalDeductions).roundToLong().toDouble()

    val rawPrincipalPart = principal / months.toDouble()
    val rawMonthlyFee = principal * rates.commission / 100.0
    val rawMonthlyTotal = rawPrincipalPart + rawMonthlyFee
    val monthlyTotal = roundToNearest250(rawMonthlyTotal)
    val principalPart = rawPrincipalPart.roundToLong().toDouble()
    val monthlyFee = rawMonthlyFee.roundToLong().toDouble()
    val totalFee = (rawMonthlyFee * months.toDouble()).roundToLong().toDouble()
    val repayment = (principal + totalFee).roundToLong().toDouble()

    return LoanCalculationResult(
      isValid = true,
      effectiveFsRate = effectiveFsRate,
      effectiveTrainingRate = effectiveTrainingRate,
      effectiveTotalDeductionRate = effectiveTotalDeductionRate,
      fsDeduction = fs,
      trainingDeduction = training,
      totalDeductions = totalDeductions,
      netAmount = net,
      principalPart = principalPart,
      monthlyFee = monthlyFee,
      monthlyTotal = monthlyTotal,
      totalFee = totalFee,
      totalRepayment = repayment,
    )
  }

  private fun roundToNearest250(value: Double): Double {
    return (kotlin.math.round(value / 250.0) * 250.0)
  }

  fun formatAmount(value: Double): String {
    if (!value.isFinite()) return "—"
    val safeValue = if (abs(value) < 0.5) 0L else value.roundToLong()
    val formatter =
      NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
        isGroupingUsed = true
      }
    return formatter.format(safeValue)
  }

  fun formatPercent(value: Double): String {
    if (!value.isFinite()) return "0%"
    val safeValue = if (abs(value) < 0.0005) 0.0 else value
    val formatter =
      NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 2
        isGroupingUsed = true
      }
    return "${formatter.format(safeValue)}%"
  }

  fun formatRateForField(value: Double): String {
    val formatter =
      DecimalFormat("0.##", DecimalFormatSymbols(Locale.US)).apply {
        isGroupingUsed = false
      }
    return formatter.format(value)
  }
}
