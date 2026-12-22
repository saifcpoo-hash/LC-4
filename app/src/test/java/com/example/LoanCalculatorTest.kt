package com.example

import com.example.model.LoanCalculator
import com.example.model.LoanRates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoanCalculatorTest {

  @Test
  fun `calculate default 10 million over 12 months matches expected outputs`() {
    val result =
      LoanCalculator.calculate(
        principal = 10_000_000.0,
        months = 12,
        rates = LoanRates.Default,
      )
    assertTrue(result.isValid)
    assertEquals(400_000.0, result.fsDeduction, 0.001)
    assertEquals(300_000.0, result.trainingDeduction, 0.001)
    assertEquals(700_000.0, result.totalDeductions, 0.001)
    assertEquals(9_300_000.0, result.netAmount, 0.001)
    assertEquals(833_333.0, result.principalPart, 0.001)
    assertEquals(50_000.0, result.monthlyFee, 0.001)
    assertEquals(883_333.0, result.monthlyTotal, 0.001)
    assertEquals(600_000.0, result.totalFee, 0.001)
    assertEquals(10_600_000.0, result.totalRepayment, 0.001)
  }

  @Test
  fun `calculate 3 million over 18 months scales 7 percent annual deduction to 10_5 percent`() {
    val result =
      LoanCalculator.calculate(
        principal = 3_000_000.0,
        months = 18,
        rates = LoanRates.Default,
      )
    assertTrue(result.isValid)
    assertEquals(6.0, result.effectiveFsRate, 0.001)
    assertEquals(4.5, result.effectiveTrainingRate, 0.001)
    assertEquals(10.5, result.effectiveTotalDeductionRate, 0.001)
    assertEquals(180_000.0, result.fsDeduction, 0.001)
    assertEquals(135_000.0, result.trainingDeduction, 0.001)
    assertEquals(315_000.0, result.totalDeductions, 0.001)
    assertEquals(2_685_000.0, result.netAmount, 0.001)
    assertEquals(270_000.0, result.totalFee, 0.001)
    assertEquals(3_270_000.0, result.totalRepayment, 0.001)
  }

  @Test
  fun `zero or negative principal yields invalid result`() {
    assertFalse(LoanCalculator.calculate(0.0, 12, LoanRates.Default).isValid)
    assertFalse(LoanCalculator.calculate(-1000.0, 12, LoanRates.Default).isValid)
  }

  @Test
  fun `normalizeDigits converts Arabic and Persian numerals`() {
    assertEquals("10000000", LoanCalculator.extractPrincipalDigits("١٠.٠٠٠.٠٠٠"))
    assertEquals("12345", LoanCalculator.extractPrincipalDigits("۱۲۳۴۵"))
    assertEquals("10.000.000", LoanCalculator.formatDottedInteger("10000000"))
    assertEquals("1.000", LoanCalculator.formatDottedInteger("1000"))
    assertEquals("", LoanCalculator.formatDottedInteger(""))
  }

  @Test
  fun `parseDecimalInput validates rates safely`() {
    assertEquals(0.5, LoanCalculator.parseDecimalInput("٠.٥")!!, 0.0001)
    assertEquals(4.25, LoanCalculator.parseDecimalInput("4.25")!!, 0.0001)
    assertEquals(0.0, LoanCalculator.parseDecimalInput("0")!!, 0.0001)
    assertNull(LoanCalculator.parseDecimalInput(""))
    assertNull(LoanCalculator.parseDecimalInput("4.2.1"))
  }

  @Test
  fun `formatting matches US locale as whole integers without decimal fractions`() {
    val result32m =
      LoanCalculator.calculate(
        principal = 32_000_000.0,
        months = 34,
        rates = LoanRates.Default,
      )
    assertEquals("6,346,667", LoanCalculator.formatAmount(result32m.totalDeductions))
    assertEquals("25,653,333", LoanCalculator.formatAmount(result32m.netAmount))
    assertEquals("1,101,176", LoanCalculator.formatAmount(result32m.monthlyTotal))
    assertEquals("9,300,000", LoanCalculator.formatAmount(9_300_000.0))
    assertEquals("883,333", LoanCalculator.formatAmount(883_333.3333))
    assertEquals("0.5%", LoanCalculator.formatPercent(0.5))
    assertEquals("7%", LoanCalculator.formatPercent(4.0 + 3.0))
  }
}
