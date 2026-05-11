package com.sb.quickmart

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sb.quickmart.databinding.ItemCategoryBinding

class CategoryAdapter(
    private val categoryList: List<CategoryModel>,
    private val onCategoryClick: ((CategoryModel) -> Unit)? = null
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    inner class CategoryViewHolder(
        val binding: ItemCategoryBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CategoryViewHolder,
        position: Int
    ) {
        val category = categoryList[position]

        with(holder.binding) {
            tvCategoryName.text = category.name
            ivCategory.setImageResource(category.iconRes)

            root.setOnClickListener {
                onCategoryClick?.invoke(category)
            }
        }
    }

    override fun getItemCount(): Int = categoryList.size
}