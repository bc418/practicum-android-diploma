package ru.practicum.android.diploma.domain.api

import ru.practicum.android.diploma.domain.models.VacancyDetailsResult

interface VacancyDetailsInteractor {

    suspend fun getVacancyDetails(id: String): VacancyDetailsResult
}
