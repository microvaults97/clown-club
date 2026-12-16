package com.ladmoqo4.tagvun.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L

    const val GRID_SIZE = 12
    const val BOARD_MAX_DP = 340
    const val BOARD_PAD_DP = 8
    const val BOARD_BORDER_DP = 2

    const val MIN_STONE_CELLS = 72
    const val STONE_CELL_SPREAD = 9
    const val MIN_FLAWS = 4
    const val FLAW_SPREAD = 5

    const val MIN_CUT_CELLS = 3
    const val MAX_CUT_CELLS = 18
    const val CELLS_PER_FACET = 3
    const val CARAT_PER_CELL = 0.08
    const val RUINED_MASS = 12

    const val MAX_STRESS = 100
    const val RISKY_STRESS = 85
    const val STRESS_PER_ADJACENT_FLAW = 6
    const val STRESS_RELIEF_PER_FLAW = 10
    const val HEAVY_PASS_PERCENT = 35
    const val HEAVY_PASS_STRESS = 25

    const val BASE_VALUE_PER_CARAT = 120.0
    const val FACET_VALUE = 40
    const val SYMMETRY_STEP = 0.1
    const val SYMMETRY_MAX = 1.4
    const val ASSIST_FACTOR = 0.85
    const val DUPLICATE_BONUS_PERCENT = 10

    const val CUT_ANIM_MS = 520L
    const val SHATTER_ANIM_MS = 1000L
    const val INSPECT_WINDOW_MS = 4000L

    const val GENERATOR_ATTEMPTS = 20
    const val SEED_STONE_PRIME = 7919L
    const val SEED_ATTEMPT_PRIME = 104729L
}
