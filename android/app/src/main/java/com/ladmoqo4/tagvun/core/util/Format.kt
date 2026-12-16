package com.ladmoqo4.tagvun.core.util

import java.util.Locale

fun formatGrouped(value: Int): String = String.format(Locale.US, "%,d", value)

fun formatCarat(value: Double): String = String.format(Locale.US, "%.2f", value)

fun formatMultiplier(value: Double): String = String.format(Locale.US, "%.1f", value)

fun formatSigned(value: Int): String =
    if (value >= 0) String.format(Locale.US, "+%d", value) else value.toString()
