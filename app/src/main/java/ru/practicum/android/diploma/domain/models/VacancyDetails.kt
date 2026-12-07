package ru.practicum.android.diploma.domain.models

data class VacancyDetails(
    val id: String,
    val name: String?,
    val salary: VacancySalary?,
    val address: VacancyAddress?,
    val experience: String?,
    val schedule: String?,
    val employment: String?,
    val contacts: VacancyContacts?,
    val description: String?,
    val employer: VacancyEmployer?,
    val areaName: String?,
    val skills: List<String>,
    val url: String?,
    val industryName: String?
)
