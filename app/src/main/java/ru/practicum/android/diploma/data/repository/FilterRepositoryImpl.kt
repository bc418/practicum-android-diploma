package ru.practicum.android.diploma.data.repository

import ru.practicum.android.diploma.data.storage.FilterStorage
import ru.practicum.android.diploma.domain.api.FilterRepository
import ru.practicum.android.diploma.domain.models.FilterParameters

class FilterRepositoryImpl(
    private val storage: FilterStorage
) : FilterRepository {
    override fun getFilterParameters(): FilterParameters {
        return FilterParameters(
            salary = storage.getSalary(),
            onlyWithSalary = storage.getOnlyWithSalary()
        )
    }

    override fun saveFilterParameters(parameters: FilterParameters) {
        storage.saveSalary(parameters.salary)
        storage.saveOnlyWithSalary(parameters.onlyWithSalary)
    }

    override fun clearFilterParameters() {
        storage.clear()
    }

}
