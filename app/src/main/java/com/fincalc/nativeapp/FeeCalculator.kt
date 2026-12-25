package com.fincalc.nativeapp

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

enum class MfsProvider(val label: String) {
  BKASH("bKash"),
  NAGAD("Nagad"),
  ROCKET("Rocket")
}

data class FeeResult(
  val fee: Double,
  val finalAmount: Double
)

object FeeCalculator {
  fun calculateCashOut(amount: Double, ratePerThousand: Double): FeeResult {
    val safeAmount = if (amount.isFinite() && amount > 0.0) amount else 0.0
    val safePerThousand = if (ratePerThousand.isFinite() && ratePerThousand > 0.0) ratePerThousand else 0.0
    val rate = safePerThousand / 1000.0
    val fee = safeAmount * rate
    return FeeResult(fee = fee, finalAmount = safeAmount + fee)
  }

  fun calculateReverse(walletBalance: Double, ratePerThousand: Double, exactMax: Boolean): FeeResult {
    val safeBalance = if (walletBalance.isFinite() && walletBalance > 0.0) walletBalance else 0.0
    val safePerThousand = if (ratePerThousand.isFinite() && ratePerThousand > 0.0) ratePerThousand else 0.0
    val rate = safePerThousand / 1000.0
    return if (exactMax) {
      val receiverGets = safeBalance / (1.0 + rate)
      val fee = safeBalance - receiverGets
      FeeResult(fee = fee, finalAmount = receiverGets)
    } else {
      val fee = safeBalance * rate
      FeeResult(fee = fee, finalAmount = safeBalance - fee)
    }
  }

  fun formatMoney(value: Double): String {
    val safe = if (value.isFinite() && value >= 0.0) value else 0.0
    return String.format(Locale.US, "%.2f", safe)
  }

  fun formatPercent(ratePerThousand: Double): String {
    val safe = if (ratePerThousand.isFinite() && ratePerThousand >= 0.0) ratePerThousand else 0.0
    val pct = safe / 10.0
    val bd = BigDecimal.valueOf(pct)
      .setScale(3, RoundingMode.HALF_UP)
      .stripTrailingZeros()
    val plain = bd.toPlainString()
    return if (plain == "-0") "0" else plain
  }

  fun sanitizeHttpUrl(url: String): String {
    val trimmed = url.trim()
    if (trimmed.isEmpty()) return ""
    val lower = trimmed.lowercase(Locale.US)
    return if (lower.startsWith("http://") || lower.startsWith("https://")) trimmed else ""
  }
}
