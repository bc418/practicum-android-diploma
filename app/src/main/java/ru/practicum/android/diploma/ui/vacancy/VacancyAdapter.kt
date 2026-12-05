package ru.practicum.android.diploma.ui.vacancy

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.practicum.android.diploma.databinding.ItemVacancyBinding
import ru.practicum.android.diploma.domain.models.Vacancy

class VacancyAdapter(
    private val onItemClick: (Vacancy) -> Unit
)  : RecyclerView.Adapter<VacancyViewHolder>(){

    private val vacancies = mutableListOf<Vacancy>()

    fun setData(items: List<Vacancy>) {
        vacancies.clear()
        vacancies.addAll(items)
        notifyDataSetChanged()
    }

    fun addItems(items: List<Vacancy>) {
        val existingIds = vacancies.mapTo(mutableListOf()) { it.id }
        val newItems = items.filter { existingIds.add(it.id) }
        if (newItems.isEmpty()) return

        val startPosition = vacancies.size
        vacancies.addAll(newItems)
        notifyItemRangeInserted(startPosition, newItems.size)
    }

    fun clear() {
        vacancies.clear()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VacancyViewHolder {
        val binding = ItemVacancyBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VacancyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VacancyViewHolder, position: Int) {
        holder.bind(vacancies[position], onItemClick)
    }

    override fun getItemCount(): Int = vacancies.size
}
