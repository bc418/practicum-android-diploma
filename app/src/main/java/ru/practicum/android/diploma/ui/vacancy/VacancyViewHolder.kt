package ru.practicum.android.diploma.ui.vacancy

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ru.practicum.android.diploma.R
import ru.practicum.android.diploma.databinding.ItemVacancyBinding
import ru.practicum.android.diploma.domain.models.Vacancy
import ru.practicum.android.diploma.util.SalaryFormatter

class VacancyViewHolder(
    private val binding: ItemVacancyBinding
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(vacancy: Vacancy, onItemClick: (Vacancy) -> Unit) {
        binding.tvVacancyName.text = buildNameWithCity(vacancy.name, vacancy.city)
        binding.tvVacancyCompany.text = vacancy.company.orEmpty()
        binding.tvVacancySalary.text = SalaryFormatter.format(vacancy.salary)
        loadLogo(vacancy.logoUrl)
        binding.root.setOnClickListener { onItemClick(vacancy) }
    }

    private fun loadLogo(url: String?) {
        Glide.with(binding.ivLogo)
            .load(url)
            .placeholder(R.drawable.logo_placeholder_32px)
            .error(R.drawable.logo_placeholder_32px)
            .into(binding.ivLogo)
    }

    private fun buildNameWithCity(name: String, city: String?): String =
        if (city.isNullOrBlank()) name else "$name, $city"
}
