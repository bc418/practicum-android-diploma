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
            salary = mapSalary(dto),
            address = mapAddress(dto),
            experience = dto.experience?.name,
            schedule = dto.schedule?.name,
            employment = dto.employment?.name,
            contacts = mapContacts(dto),
            description = dto.description,
            employer = mapEmployer(dto),
            areaName = dto.area?.name,
            skills = dto.keySkills ?: emptyList(),
            url = dto.url,
            industryName = dto.industry?.name
        )
    }

    private fun mapSalary(dto: VacancyDetailsDto): VacancySalary? {
        return dto.salary?.let { VacancySalary(it.from, it.to, it.currency) }
    }

    private fun mapAddress(dto: VacancyDetailsDto): VacancyAddress? {
        return dto.address?.let {
            VacancyAddress(
                city = it.city,
                street = it.street,
                building = it.building,
                raw = it.raw
            )
        }
    }

    private fun mapContacts(dto: VacancyDetailsDto): VacancyContacts? {
        return dto.contacts?.let {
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
        }
    }

    private fun mapEmployer(dto: VacancyDetailsDto): VacancyEmployer? {
        return dto.employer?.let {
            VacancyEmployer(
                name = it.name,
                logoUrl = it.logo
            )
        }
    }
}
