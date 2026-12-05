package ru.practicum.android.diploma.domain.models

data class VacancySearchResult(
    val items: List<Vacancy>,
    val found: Int,
    val page: Int,
    val pages: Int
)
