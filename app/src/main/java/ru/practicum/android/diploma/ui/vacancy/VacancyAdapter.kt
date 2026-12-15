package ru.practicum.android.diploma.ui.vacancy

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.practicum.android.diploma.databinding.ItemLoadingFooterBinding
import ru.practicum.android.diploma.databinding.ItemVacancyBinding
import ru.practicum.android.diploma.domain.models.Vacancy

class VacancyAdapter(
    private val onItemClick: (Vacancy) -> Unit
) : ListAdapter<VacancyListItem, RecyclerView.ViewHolder>(VacancyDiffCallback()) {

    fun setData(items: List<Vacancy>) {
        submitList(items.map { VacancyListItem.VacancyItem(it) })
    }

    fun showLoadingFooter() {
        val currentList = currentList.toMutableList()
        if (currentList.lastOrNull() !is VacancyListItem.LoadingFooter) {
            currentList.add(VacancyListItem.LoadingFooter)
            submitList(currentList)
        }
    }

    fun hideLoadingFooter() {
        val currentList = currentList.toMutableList()
        if (currentList.lastOrNull() is VacancyListItem.LoadingFooter) {
            currentList.removeAt(currentList.size - 1)
            submitList(currentList)
        }
    }
    fun clear() {
       submitList(emptyList())
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is VacancyListItem.VacancyItem -> VIEW_TYPE_VACANCY
            is VacancyListItem.LoadingFooter -> VIEW_TYPE_LOADING
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_VACANCY -> VacancyViewHolder(ItemVacancyBinding.inflate(inflater, parent, false))
            VIEW_TYPE_LOADING -> LoadingViewHolder(ItemLoadingFooterBinding.inflate(inflater, parent, false))
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is VacancyViewHolder -> {
                val item = getItem(position)
                if (item is VacancyListItem.VacancyItem) {
                    holder.bind(item.vacancy, onItemClick)
                }
            }

            is LoadingViewHolder -> { /* биндить нечего */
            }
        }
    }

    class LoadingViewHolder(binding: ItemLoadingFooterBinding) :
        RecyclerView.ViewHolder(binding.root)

    companion object {
        private const val VIEW_TYPE_VACANCY = 0
        private const val VIEW_TYPE_LOADING = 1
    }
}
