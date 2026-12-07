package ru.practicum.android.diploma.ui.vacancy

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PaginationScrollListener(
    private val onLoadMore: () -> Unit
) : RecyclerView.OnScrollListener() {

    private var isLoading = false
    private var isLastPage = false

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        super.onScrolled(recyclerView, dx, dy)

        if (dy <= 0 || isLoading || isLastPage) return

        (recyclerView.layoutManager as? LinearLayoutManager)?.let { layoutManager ->
            val visibleItemCount = layoutManager.childCount
            val totalItemCount = layoutManager.itemCount
            val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

            if (visibleItemCount + firstVisibleItemPosition + THRESHOLD >= totalItemCount) {
                onLoadMore()
            }
        }
    }

    fun setLoading(isLoading: Boolean) {
        this.isLoading = isLoading
    }

    fun setLastPage(isLastPage: Boolean) {
        this.isLastPage = isLastPage
    }

    private companion object {
        const val THRESHOLD = 5
    }
}
