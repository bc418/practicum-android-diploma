package ru.practicum.android.diploma.domain.models

data class VacancyContacts(
    val name: String?,
    val email: String?,
    val phones: List<VacancyPhone>
)
