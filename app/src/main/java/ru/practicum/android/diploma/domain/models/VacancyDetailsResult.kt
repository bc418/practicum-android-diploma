package ru.practicum.android.diploma.domain.models

sealed interface VacancyDetailsResult {

    data class Success(val data: VacancyDetails) : VacancyDetailsResult

    data object NoInternet : VacancyDetailsResult

    data object NotFound : VacancyDetailsResult

    data object Error : VacancyDetailsResult
}
