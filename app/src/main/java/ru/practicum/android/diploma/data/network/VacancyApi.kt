package ru.practicum.android.diploma.data.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.QueryMap
import ru.practicum.android.diploma.data.dto.VacancyDetailsDto
import ru.practicum.android.diploma.data.dto.VacancySearchResponse

interface VacancyApi {

    @GET("vacancies")
    suspend fun searchVacancies(@QueryMap options: Map<String, String>): VacancySearchResponse

    @GET("vacancies/{vacancy_id}")
    suspend fun getVacancyDetails(@Path("vacancy_id") vacancyId: String): VacancyDetailsDto
}
