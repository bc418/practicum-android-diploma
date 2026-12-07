package ru.practicum.android.diploma.data.dto

import com.google.gson.annotations.SerializedName

data class VacancyDetailsDto(
    val id: String,
    val name: String?,
    val salary: VacancySalaryDto?,
    val address: VacancyAddressDto?,
    val experience: ExperienceDto?,
    val schedule: ScheduleDto?,
    val employment: EmploymentDto?,
    val contacts: ContactsDto?,
    val description: String?,
    val employer: EmployerDto?,
    val area: AreaDto?,
    @SerializedName("skills")
    val keySkills: List<String>?,
    val url: String?,
    val industry: IndustryDto?
)

data class VacancyAddressDto(
    val id: String?,
    val city: String?,
    val street: String?,
    val building: String?,
    val raw: String?
)

data class ExperienceDto(
    val id: String?,
    val name: String?
)

data class ScheduleDto(
    val id: String?,
    val name: String?
)

data class EmploymentDto(
    val id: String?,
    val name: String?
)

data class ContactsDto(
    val id: String?,
    val name: String?,
    val email: String?,
    val phones: List<PhoneDto>?
)

data class PhoneDto(
    val comment: String?,
    val formatted: String?
)

data class EmployerDto(
    val id: String?,
    val name: String?,
    val logo: String?
)

data class AreaDto(
    val id: String?,
    @SerializedName("parent_id")
    val parentId: String?,
    val name: String?,
    val areas: List<AreaDto>?
)

data class IndustryDto(
    val id: String?,
    val name: String?
)
