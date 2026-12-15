package ru.practicum.android.diploma.util

import android.content.Context
import ru.practicum.android.diploma.R
import ru.practicum.android.diploma.domain.models.VacancySalary

object SalaryFormatter {
    private const val DIGIT_GROUP_SIZE = 3
    private val currencySymbols = mapOf(
        "RUR" to "₽",
        "RUB" to "₽",
        "BYR" to "Br",
        "USD" to "$",
        "EUR" to "€",
        "KZT" to "₸",
        "UAH" to "₴",
        "AZN" to "₼",
        "UZS" to "сўм",
        "GEL" to "₾",
        "KGT" to "сом"
    )
    fun format(context: Context, salary: VacancySalary?): String = format(
        context,
        from = salary?.from,
        to = salary?.to,
        currency = salary?.currency
    )
    fun format(context: Context, from: Int?, to: Int?, currency: String?): String {
        val symbol = currencySymbols[currency] ?: currency.orEmpty()
        return when {
            from == null && to == null -> context.getString(R.string.salary_not_specified)
            from != null && to == null -> context.getString(R.string.salary_from, formatNumber(from), symbol)
            from == null && to != null -> context.getString(R.string.salary_to, formatNumber(to), symbol)
            else -> context.getString(R.string.salary_from_to, formatNumber(from!!), formatNumber(to!!), symbol)
        }
    }
    private fun formatNumber(number: Int): String = number.toString()
        .reversed()
        .chunked(DIGIT_GROUP_SIZE)
        .joinToString(" ")
        .reversed()
}
