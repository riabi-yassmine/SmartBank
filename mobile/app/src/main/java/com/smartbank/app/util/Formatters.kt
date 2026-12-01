package com.smartbank.app.util

import com.smartbank.app.data.model.BankTransaction
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 1250.5 -> "1 250,500 DT" */
fun Double.toMoney(): String = String.format(Locale.FRANCE, "%,.3f DT", this)

/** 2026-11 -> "Novembre 2026" */
fun YearMonth.toLabel(): String =
    format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.FRENCH)).replaceFirstChar { it.uppercase() }

/** "2026-11-28" -> "2026-11" */
fun BankTransaction.monthKey(): String = date.take(7)
