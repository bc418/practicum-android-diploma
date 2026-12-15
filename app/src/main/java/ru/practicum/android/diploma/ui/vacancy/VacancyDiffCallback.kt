package ru.practicum.android.diploma.ui.vacancy

import androidx.recyclerview.widget.DiffUtil

class VacancyDiffCallback : DiffUtil.ItemCallback<VacancyListItem>() {

    override fun areItemsTheSame(oldItem: VacancyListItem, newItem: VacancyListItem): Boolean {
        return when (oldItem) {
            is VacancyListItem.VacancyItem ->
                newItem is VacancyListItem.VacancyItem && oldItem.vacancy.id == newItem.vacancy.id

            is VacancyListItem.LoadingFooter ->
                newItem is VacancyListItem.LoadingFooter
        }
    }

    override fun areContentsTheSame(oldItem: VacancyListItem, newItem: VacancyListItem): Boolean {
        return when (oldItem) {
            is VacancyListItem.VacancyItem ->
                newItem is VacancyListItem.VacancyItem && oldItem.vacancy == newItem.vacancy

            is VacancyListItem.LoadingFooter ->
                newItem is VacancyListItem.LoadingFooter
        }
    }
}
