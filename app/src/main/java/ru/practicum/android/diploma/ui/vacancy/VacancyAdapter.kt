package ru.practicum.android.diploma.ui.vacancy

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ru.practicum.android.diploma.databinding.ItemLoadingFooterBinding
import ru.practicum.android.diploma.databinding.ItemVacancyBinding
import ru.practicum.android.diploma.domain.models.Vacancy

class VacancyAdapter(
    private val onItemClick: (Vacancy) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val vacancies = mutableListOf<Vacancy>()
    private var showLoading = false

    fun setData(items: List<Vacancy>) {
        vacancies.clear()
        vacancies.addAll(items)
        showLoading = false
        notifyDataSetChanged()
    }

    fun showLoadingFooter() {
        if (showLoading) return
        showLoading = true
        notifyDataSetChanged()
    }

    fun clear() {
        vacancies.clear()
        showLoading = false
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return if (showLoading && position == vacancies.size) {
            VIEW_TYPE_LOADING
        } else {
            VIEW_TYPE_VACANCY
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_VACANCY -> {
                val binding = ItemVacancyBinding.inflate(inflater, parent, false)
                VacancyViewHolder(binding)
            }

            VIEW_TYPE_LOADING -> {
                val binding = ItemLoadingFooterBinding.inflate(inflater, parent, false)
                LoadingViewHolder(binding)
            }

            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is VacancyViewHolder -> holder.bind(vacancies[position], onItemClick)
            is LoadingViewHolder -> { /* биндить нечего */
            }
        }
    }

    override fun getItemCount(): Int {
        val count = vacancies.size + if (showLoading) 1 else 0
        return count
    }

    class LoadingViewHolder(binding: ItemLoadingFooterBinding) :
        RecyclerView.ViewHolder(binding.root)

    companion object {
        private const val VIEW_TYPE_VACANCY = 0
        private const val VIEW_TYPE_LOADING = 1
    }
}
