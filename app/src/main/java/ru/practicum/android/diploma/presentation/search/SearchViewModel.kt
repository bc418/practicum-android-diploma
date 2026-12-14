package ru.practicum.android.diploma.presentation.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import ru.practicum.android.diploma.domain.api.FilterInteractor
import ru.practicum.android.diploma.domain.api.SearchInteractor
import ru.practicum.android.diploma.domain.models.FilterParameters
import ru.practicum.android.diploma.domain.models.SearchResult
import ru.practicum.android.diploma.domain.models.VacancySearchResult
import ru.practicum.android.diploma.util.SEARCH_DEBOUNCE_DELAY
import kotlin.coroutines.coroutineContext

class SearchViewModel(
    private val interactor: SearchInteractor,
    private val filterInteractor: FilterInteractor
) : ViewModel() {

    private val _state = MutableLiveData<SearchState>(SearchState.Idle)
    val state: LiveData<SearchState> = _state
    private val _hasActiveFilters = MutableLiveData(filterInteractor.hasActiveFilters())
    val hasActiveFilters: LiveData<Boolean> = _hasActiveFilters
    private var sessionFilterParameters: FilterParameters = FilterParameters()

    var searchQuery = ""
        private set
    private var searchJob: Job? = null

    fun onQueryChanged(query: String) {
        if (query.isBlank()) {
            clearSearch()
            return
        }
        searchJob?.cancel()
        searchQuery = query
        sessionFilterParameters = filterInteractor.getFilterParameters()
        _state.value = SearchState.Pending
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_DELAY)
            _state.value = SearchState.Loading
            _state.value = handleFirstPage(requestPage(query, page = 1))
            refreshFilterState()
        }
    }

    private suspend fun requestPage(query: String, page: Int): SearchResult {
        val result = interactor.searchVacancies(
            text = query,
            page = page,
            salary = sessionFilterParameters.salary,
            onlyWithSalary = sessionFilterParameters.onlyWithSalary
        )
        coroutineContext.ensureActive()
        return result
    }

    fun refreshFilterState() {
        _hasActiveFilters.value = filterInteractor.hasActiveFilters()
    }

    private fun handleFirstPage(result: SearchResult): SearchState = when (result) {
        is SearchResult.Success -> firstPageState(result.data)
        SearchResult.NoInternet -> SearchState.Error(SearchState.ErrorType.NO_INTERNET)
        SearchResult.Error -> SearchState.Error(SearchState.ErrorType.OTHER)
    }

    private fun firstPageState(data: VacancySearchResult): SearchState = when {
        data.page != 1 -> SearchState.Error(SearchState.ErrorType.OTHER)
        data.items.isEmpty() -> SearchState.Empty
        else -> SearchState.Success(
            vacancies = data.items.distinctBy { it.id },
            pages = data.pages,
            page = data.page,
            found = data.found
        )
    }

    fun loadNextPage() {
        val current = _state.value as? SearchState.Success ?: return
        if (current.isNextPageLoading || !current.hasNextPage) return

        val query = searchQuery
        val nextPage = current.page + 1
        val job = viewModelScope.launch(start = CoroutineStart.LAZY) {
            val result = requestPage(query, nextPage)
            _state.value = handleNextPage(current, result, nextPage)
        }
        searchJob = job
        _state.value = current.copy(isNextPageLoading = true, nextPageError = null)
        job.start()
    }

    fun onNextPageErrorShow() {
        val current = _state.value as? SearchState.Success ?: return
        if (current.nextPageError != null) {
            _state.value = current.copy(nextPageError = null)
        }
    }

    private fun handleNextPage(
        current: SearchState.Success,
        result: SearchResult,
        requestedPage: Int
    ): SearchState.Success = when (result) {
        is SearchResult.Success -> appendPage(current, result.data, requestedPage)
        SearchResult.NoInternet -> paginationError(current, SearchState.ErrorType.NO_INTERNET)
        SearchResult.Error -> paginationError(current, SearchState.ErrorType.OTHER)
    }

    private fun appendPage(
        current: SearchState.Success,
        data: VacancySearchResult,
        requestedPage: Int
    ): SearchState.Success {
        if (data.page != requestedPage) return paginationError(current, SearchState.ErrorType.OTHER)

        return current.copy(
            vacancies = (current.vacancies + data.items).distinctBy { it.id },
            pages = data.pages,
            page = data.page,
            found = data.found,
            isNextPageLoading = false,
            nextPageError = null
        )
    }

    private fun paginationError(
        current: SearchState.Success,
        reason: SearchState.ErrorType
    ): SearchState.Success = current.copy(isNextPageLoading = false, nextPageError = reason)

    fun clearSearch() {
        searchJob?.cancel()
        searchJob = null
        searchQuery = ""
        sessionFilterParameters = FilterParameters()
        _state.value = SearchState.Idle
    }

    fun applyFilters() {
        if (searchQuery.isBlank()) return
        sessionFilterParameters = filterInteractor.getFilterParameters()
        searchJob?.cancel()
        _state.value = SearchState.Pending
        searchJob = viewModelScope.launch {
            _state.value = SearchState.Loading
            _state.value = handleFirstPage(requestPage(searchQuery, page = 1))
            refreshFilterState()
        }
    }

    override fun onCleared() {
        super.onCleared()
        searchJob?.cancel()
    }
}
