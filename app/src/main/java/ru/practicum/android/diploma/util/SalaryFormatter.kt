package ru.practicum.android.diploma.util

import ru.practicum.android.diploma.domain.models.VacancySalary

object SalaryFormatter {

    private const val SALARY_NOT_SPECIFIED = "Зарплата не указана"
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
    fun format(salary: VacancySalary?): String = format(
        from = salary?.from,
        to = salary?.to,
        currency = salary?.currency
    )
    fun format(from: Int?, to: Int?, currency: String?): String {
        val symbol = currencySymbols[currency] ?: currency.orEmpty()
        return when {
            from == null && to == null -> SALARY_NOT_SPECIFIED
            from != null && to == null -> "от ${formatNumber(from)} $symbol"
            from == null && to != null -> "до ${formatNumber(to)} $symbol"
            else -> "от ${formatNumber(from!!)} до ${formatNumber(to!!)} $symbol"
        }
    }
    private fun formatNumber(number: Int): String = number.toString()
        .reversed()
        .chunked(DIGIT_GROUP_SIZE)
        .joinToString(" ")
        .reversed()
}
