package ru.practicum.android.diploma.data.dto

data class VacancyDto(
    val id: String,
    val name: String,
    val company: String?,
    val city: String?,
    val salary: VacancySalaryDto?,
    val logo: String?
)
