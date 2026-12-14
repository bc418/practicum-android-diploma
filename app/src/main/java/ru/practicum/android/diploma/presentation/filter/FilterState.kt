package ru.practicum.android.diploma.presentation.filter

data class FilterState(
    val salaryText: String = "",
    val onlyWithSalary: Boolean = false
) {
    val hasSalary: Boolean
        get() = salaryText.isNotEmpty()

    val hasActiveFilters: Boolean
        get() = hasSalary || onlyWithSalary
}
