package com.fincalc.nativeapp

import org.junit.Assert.assertEquals
import org.junit.Test

class FeeCalculatorTest {

  @Test
  fun cashOut_standardBkashRate() {
    val res = FeeCalculator.calculateCashOut(amount = 1000.0, ratePerThousand = 18.5)
    assertEquals(18.5, res.fee, 0.0001)
    assertEquals(1018.5, res.finalAmount, 0.0001)
  }

  @Test
  fun reverse_standardAndMax() {
    val std = FeeCalculator.calculateReverse(walletBalance = 1000.0, ratePerThousand = 15.0, exactMax = false)
    assertEquals(15.0, std.fee, 0.0001)
    assertEquals(985.0, std.finalAmount, 0.0001)

    val max = FeeCalculator.calculateReverse(walletBalance = 1015.0, ratePerThousand = 15.0, exactMax = true)
    assertEquals(15.0, max.fee, 0.0001)
    assertEquals(1000.0, max.finalAmount, 0.0001)
  }

  @Test
  fun zeroAndNegativeInputs_clampedSafely() {
    val zeroRate = FeeCalculator.calculateCashOut(amount = 500.0, ratePerThousand = 0.0)
    assertEquals(0.0, zeroRate.fee, 0.0001)
    assertEquals(500.0, zeroRate.finalAmount, 0.0001)

    val negativeAmt = FeeCalculator.calculateCashOut(amount = -100.0, ratePerThousand = 18.5)
    assertEquals(0.0, negativeAmt.fee, 0.0001)
    assertEquals(0.0, negativeAmt.finalAmount, 0.0001)
  }

  @Test
  fun formatPercent_stripsTrailingZeros() {
    assertEquals("1.85", FeeCalculator.formatPercent(18.5))
    assertEquals("1.395", FeeCalculator.formatPercent(13.95))
    assertEquals("1.5", FeeCalculator.formatPercent(15.0))
    assertEquals("0.9", FeeCalculator.formatPercent(9.0))
    assertEquals("0", FeeCalculator.formatPercent(0.0))
  }

  @Test
  fun sanitizeHttpUrl_blocksUnsafeSchemes() {
    assertEquals("", FeeCalculator.sanitizeHttpUrl("javascript:alert(1)"))
    assertEquals("", FeeCalculator.sanitizeHttpUrl("file:///etc/passwd"))
    assertEquals("https://m.me/romanzayn", FeeCalculator.sanitizeHttpUrl("  https://m.me/romanzayn "))
  }
}
