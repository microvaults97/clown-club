package com.ladmoqo4.tagvun.domain.usecase

import com.ladmoqo4.tagvun.core.config.GameConfig
import com.ladmoqo4.tagvun.domain.model.Gem
import com.ladmoqo4.tagvun.domain.model.Outcome
import com.ladmoqo4.tagvun.domain.model.RoundResult
import kotlin.math.min
import kotlin.math.roundToInt

class AppraiseRoundUseCase {

    operator fun invoke(
        outcome: Outcome,
        gem: Gem,
        mass: Int,
        flaws: Int,
        facets: Int,
        distinctAngles: Int,
        assistMarkers: Boolean,
        alreadyOwned: Boolean
    ): RoundResult {
        val carat = mass * GameConfig.CARAT_PER_CELL
        val clarity = (100 - GameConfig.STRESS_RELIEF_PER_FLAW * flaws).coerceIn(10, 100)
        val symmetry = min(
            1.0 + GameConfig.SYMMETRY_STEP * distinctAngles,
            GameConfig.SYMMETRY_MAX
        )
        val assistFactor = if (assistMarkers) GameConfig.ASSIST_FACTOR else 1.0
        val raw = if (outcome == Outcome.SHATTERED) {
            0
        } else {
            val base = carat * GameConfig.BASE_VALUE_PER_CARAT
            ((base * clarity / 100.0 * symmetry + facets * GameConfig.FACET_VALUE) * assistFactor)
                .roundToInt()
        }
        val qualifies = outcome != Outcome.SHATTERED && raw >= gem.threshold
        val duplicate = qualifies && alreadyOwned
        val dust = if (duplicate) {
            raw + raw * GameConfig.DUPLICATE_BONUS_PERCENT / 100
        } else {
            raw
        }
        return RoundResult(
            outcome = outcome,
            gemId = gem.id,
            gemNameRes = gem.nameRes,
            gemTint = gem.tint,
            carat = if (outcome == Outcome.SHATTERED) 0.0 else carat,
            clarity = if (outcome == Outcome.SHATTERED) 0 else clarity,
            symmetry = symmetry,
            facets = facets,
            targetFacets = gem.targetFacets,
            dust = dust,
            gemAwarded = qualifies && !alreadyOwned,
            duplicate = duplicate
        )
    }
}
