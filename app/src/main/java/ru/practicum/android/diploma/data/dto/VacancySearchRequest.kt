package ru.practicum.android.diploma.data.dto

data class VacancySearchRequest(
    val text: String,
    val page: Int,
    val salary: Int?,
    val onlyWithSalary: Boolean?
)

fun VacancySearchRequest.toQueryMap(): Map<String, String> = buildMap {
    put("text", text)
    put("page", page.toString())
    salary?.let { put("salary", it.toString()) }
    onlyWithSalary?.let { put("only_with_salary", it.toString()) }
}
