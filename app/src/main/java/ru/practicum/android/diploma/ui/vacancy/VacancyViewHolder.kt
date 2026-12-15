package ru.practicum.android.diploma.ui.vacancy

import androidx.recyclerview.widget.RecyclerView
import ru.practicum.android.diploma.databinding.ItemVacancyBinding
import ru.practicum.android.diploma.domain.models.Vacancy
import ru.practicum.android.diploma.util.SalaryFormatter
import ru.practicum.android.diploma.util.image.loadVacancyLogo

class VacancyViewHolder(
    private val binding: ItemVacancyBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(vacancy: Vacancy, onItemClick: (Vacancy) -> Unit) {
        binding.tvVacancyName.text = buildNameWithCity(vacancy.name, vacancy.city)
        binding.tvVacancyCompany.text = vacancy.company.orEmpty()
        binding.tvVacancySalary.text = SalaryFormatter.format(itemView.context, vacancy.salary)
        binding.ivLogo.loadVacancyLogo(vacancy.logoUrl)
        binding.root.setOnClickListener { onItemClick(vacancy) }
    }

    private fun buildNameWithCity(name: String, city: String?): String =
        if (city.isNullOrBlank()) name else "$name, $city"
}
