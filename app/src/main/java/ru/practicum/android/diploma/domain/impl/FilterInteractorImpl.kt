package ru.practicum.android.diploma.domain.impl

import ru.practicum.android.diploma.domain.api.FilterInteractor
import ru.practicum.android.diploma.domain.api.FilterRepository
import ru.practicum.android.diploma.domain.models.FilterParameters

class FilterInteractorImpl(
    private val repository: FilterRepository
) : FilterInteractor {

    override fun getFilterParameters(): FilterParameters {
        return repository.getFilterParameters()
    }

    override fun saveFilterParameters(parameters: FilterParameters) {
        repository.saveFilterParameters(parameters)
    }

    override fun clearFilterParameters() {
        repository.clearFilterParameters()
    }

    override fun hasActiveFilters(): Boolean {
        val parameters = repository.getFilterParameters()
        return parameters.salary != null || parameters.onlyWithSalary
    }
}
