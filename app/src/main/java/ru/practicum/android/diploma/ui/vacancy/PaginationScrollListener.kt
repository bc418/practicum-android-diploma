package ru.practicum.android.diploma.ui.vacancy

import android.util.Log
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PaginationScrollListener(
    private val onLoadMore: () -> Unit
) : RecyclerView.OnScrollListener() {

    private var isLoading = false
    private var isLastPage = false

    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
        super.onScrolled(recyclerView, dx, dy)

        if (dy <= 0) return
        if (isLoading || isLastPage) return

        val layoutManager = recyclerView.layoutManager as? LinearLayoutManager ?: return
        val visibleItemCount = layoutManager.childCount
        val totalItemCount = layoutManager.itemCount
        val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

        if (visibleItemCount + firstVisibleItemPosition + THRESHOLD >= totalItemCount) {
            onLoadMore()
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
