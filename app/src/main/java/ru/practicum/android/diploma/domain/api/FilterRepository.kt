package ru.practicum.android.diploma.domain.api

import ru.practicum.android.diploma.domain.models.FilterParameters

interface FilterRepository {

    fun getFilterParameters(): FilterParameters

    fun saveFilterParameters(parameters: FilterParameters)

    fun clearFilterParameters()
}
