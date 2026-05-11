package com.sb.quickmart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SearchAdapter(
    private val searchList: MutableList<SearchItemModel>,
    private val isRecentSearch: Boolean = false,
    private val onItemClick: (SearchItemModel) -> Unit,
    private val onRemoveClick: ((SearchItemModel, Int) -> Unit)? = null
) : RecyclerView.Adapter<SearchAdapter.SearchViewHolder>() {

    inner class SearchViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        val tvText: TextView = if (isRecentSearch) {
            itemView.findViewById(R.id.tvSearchText)
        } else {
            itemView.findViewById(R.id.tvSuggestionText)
        }

        val btnRemove: ImageView? = if (isRecentSearch) {
            itemView.findViewById(R.id.btnRemove)
        } else {
            null
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SearchViewHolder {

        val layoutId = if (isRecentSearch) {
            R.layout.item_recent_search
        } else {
            R.layout.item_search_suggestion
        }

        val view = LayoutInflater.from(parent.context)
            .inflate(layoutId, parent, false)

        return SearchViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: SearchViewHolder,
        position: Int
    ) {
        val item = searchList[position]

        holder.tvText.text = item.text

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }

        holder.btnRemove?.setOnClickListener {
            onRemoveClick?.invoke(item, position)
        }
    }

    override fun getItemCount(): Int = searchList.size

    // =========================================================
    // Helper Methods
    // =========================================================

    fun updateData(newList: List<SearchItemModel>) {
        searchList.clear()
        searchList.addAll(newList)
        notifyDataSetChanged()
    }

    fun removeItem(position: Int) {
        if (position in searchList.indices) {
            searchList.removeAt(position)
            notifyItemRemoved(position)
        }
    }

    fun clearAll() {
        searchList.clear()
        notifyDataSetChanged()
    }
}