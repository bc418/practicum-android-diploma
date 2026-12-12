package ru.practicum.android.diploma.data.mapper

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ru.practicum.android.diploma.data.db.entity.FavoriteVacancyEntity
import ru.practicum.android.diploma.domain.models.Vacancy
import ru.practicum.android.diploma.domain.models.VacancyAddress
import ru.practicum.android.diploma.domain.models.VacancyContacts
import ru.practicum.android.diploma.domain.models.VacancyDetails
import ru.practicum.android.diploma.domain.models.VacancyEmployer
import ru.practicum.android.diploma.domain.models.VacancySalary

class FavoritesVacancyMapper(
    private val gson: Gson = Gson()
) {
    fun mapToVacancy(entity: FavoriteVacancyEntity): Vacancy {
        val employer = entity.employer?.let {
            gson.fromJson(it, VacancyEmployer::class.java)
        }
        return Vacancy(
            id = entity.id,
            name = entity.name,
            company = employer?.name,
            city = entity.area,
            salary = entity.salary?.let { gson.fromJson(it, VacancySalary::class.java) },
            logoUrl = employer?.logoUrl
        )
    }

    fun mapToVacancyList(entities: List<FavoriteVacancyEntity>): List<Vacancy> =
        entities.map { mapToVacancy(it) }

    fun mapToVacancyDetails(entity: FavoriteVacancyEntity): VacancyDetails {
        val salaryType = object : TypeToken<VacancySalary>() {}.type
        val addressType = object : TypeToken<VacancyAddress>() {}.type
        val contactsType = object : TypeToken<VacancyContacts>() {}.type
        val employerType = object : TypeToken<VacancyEmployer>() {}.type
        val skillsType = object : TypeToken<List<String>>() {}.type

        return VacancyDetails(
            id = entity.id,
            name = entity.name,
            salary = entity.salary?.let { gson.fromJson(it, salaryType) },
            address = entity.address?.let { gson.fromJson(it, addressType) },
            experience = entity.experience,
            schedule = entity.schedule,
            employment = entity.employment,
            contacts = entity.contacts?.let { gson.fromJson(it, contactsType) },
            description = entity.description,
            employer = entity.employer?.let { gson.fromJson(it, employerType) },
            areaName = entity.area,
            skills = entity.skills?.let { gson.fromJson(it, skillsType) } ?: emptyList(),
            url = entity.url,
            industryName = entity.industry
        )
    }

    fun mapToEntity(details: VacancyDetails): FavoriteVacancyEntity {
        return FavoriteVacancyEntity(
            id = details.id,
            name = details.name.orEmpty(),
            description = details.description,
            salary = details.salary?.let { gson.toJson(it) },
            address = details.address?.let { gson.toJson(it) },
            experience = details.experience,
            schedule = details.schedule,
            employment = details.employment,
            contacts = details.contacts?.let { gson.toJson(it) },
            employer = details.employer?.let { gson.toJson(it) },
            area = details.areaName,
            skills = gson.toJson(details.skills),
            url = details.url,
            industry = details.industryName,
            addedAt = System.currentTimeMillis()
        )
    }
}
