package ru.practicum.android.diploma.data.mapper

import ru.practicum.android.diploma.data.dto.VacancyDetailsDto
import ru.practicum.android.diploma.domain.models.VacancyAddress
import ru.practicum.android.diploma.domain.models.VacancyContacts
import ru.practicum.android.diploma.domain.models.VacancyDetails
import ru.practicum.android.diploma.domain.models.VacancyEmployer
import ru.practicum.android.diploma.domain.models.VacancyPhone
import ru.practicum.android.diploma.domain.models.VacancySalary

class VacancyDetailsMapper {
    fun map(dto: VacancyDetailsDto): VacancyDetails {
        return VacancyDetails(
            id = dto.id,
            name = dto.name,
            salary = dto.salary?.let { VacancySalary(it.from, it.to, it.currency) },
            address = dto.address?.let {
                VacancyAddress(
                    city = it.city,
                    street = it.street,
                    building = it.building,
                    raw = it.raw
                )
            },
            experience = dto.experience?.name,
            schedule = dto.schedule?.name,
            employment = dto.employment?.name,
            contacts = dto.contacts?.let {
                VacancyContacts(
                    name = it.name,
                    email = it.email,
                    phones = it.phones?.map { phone ->
                        VacancyPhone(
                            formatted = phone.formatted,
                            comment = phone.comment
                        )
                    } ?: emptyList()
                )
            },
            description = dto.description,
            employer = dto.employer?.let {
                VacancyEmployer(
                    name = it.name,
                    logoUrl = it.logo
                )
            },
            areaName = dto.area?.name,
            skills = dto.keySkills ?: emptyList(),
            url = dto.url,
            industryName = dto.industry?.name
        )
    }
}
