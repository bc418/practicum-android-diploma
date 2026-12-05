package ru.practicum.android.diploma.data.mapper

import ru.practicum.android.diploma.data.dto.VacancyDto
import ru.practicum.android.diploma.data.dto.VacancySearchResponse
import ru.practicum.android.diploma.domain.models.Vacancy
import ru.practicum.android.diploma.domain.models.VacancySalary
import ru.practicum.android.diploma.domain.models.VacancySearchResult

class VacancyMapper {

    fun mapToSearchResult(response: VacancySearchResponse): VacancySearchResult {
        return VacancySearchResult(
            items = response.items.map(::mapToVacancy),
            found = response.found,
            page = response.page,
            pages = response.pages
        )
    }

    private fun mapToVacancy(dto: VacancyDto): Vacancy {
        return Vacancy(
            id = dto.id,
            name = dto.name,
            company = dto.company,
            city = dto.city,
            salary = dto.salary?.let { VacancySalary(it.from, it.to, it.currency) },
            logoUrl = dto.logo
        )
    }
}
