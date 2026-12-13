package com.example.domain.engine

import kotlin.math.max
import kotlin.math.min

/**
 * Bayesian Knowledge Tracing (BKT) engine for 5th-grade fraction competencies.
 */
object BktEngine {
  const val DEFAULT_P_INIT = 0.25
  const val DEFAULT_P_TRANSIT = 0.22
  const val DEFAULT_P_SLIP = 0.10
  const val DEFAULT_P_GUESS = 0.22
  const val MASTERY_THRESHOLD = 0.75
  const val SUPPORT_THRESHOLD = 0.40

  fun updateMastery(
    prior: Double,
    isCorrect: Boolean,
    usedHints: Int = 0,
    pTransit: Double = DEFAULT_P_TRANSIT,
    pSlip: Double = DEFAULT_P_SLIP,
    pGuess: Double = DEFAULT_P_GUESS,
  ): Double {
    val clampedPrior = prior.coerceIn(0.05, 0.99)
    val effectiveSlip = if (usedHints > 0 && isCorrect) min(0.28, pSlip + 0.06 * usedHints) else pSlip

    val posterior = if (isCorrect) {
      val num = clampedPrior * (1.0 - effectiveSlip)
      val den = num + (1.0 - clampedPrior) * pGuess
      if (den <= 0.0) clampedPrior else num / den
    } else {
      val num = clampedPrior * effectiveSlip
      val den = num + (1.0 - clampedPrior) * (1.0 - pGuess)
      if (den <= 0.0) clampedPrior else num / den
    }

    val next = posterior + (1.0 - posterior) * (if (isCorrect) pTransit else pTransit * 0.35)
    return max(0.05, min(0.99, next))
  }

  fun nextSpacedReviewMillis(nowMs: Long, pMastery: Double, streak: Int): Long {
    val hours = when {
      pMastery >= 0.88 && streak >= 3 -> 72L
      pMastery >= MASTERY_THRESHOLD -> 24L
      pMastery >= 0.55 -> 6L
      else -> 1L
    }
    return nowMs + hours * 3_600_000L
  }
}
