package com.sb.quickmart

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sb.quickmart.databinding.ItemBannerBinding
import androidx.core.graphics.toColorInt

class BannerAdapter(
    private val bannerList: List<BannerModel>
) : RecyclerView.Adapter<BannerAdapter.BannerViewHolder>() {

    inner class BannerViewHolder(
        val binding: ItemBannerBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BannerViewHolder {
        val binding = ItemBannerBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BannerViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: BannerViewHolder,
        position: Int
    ) {
        val banner = bannerList[position]

        with(holder.binding) {
            // Set banner content
            tvBannerTitle.text = banner.title
            tvBannerDescription.text = banner.description
            btnBannerAction.text = banner.buttonText
            ivBannerImage.setImageResource(banner.imageRes)

            // Set dynamic background color
            root.setCardBackgroundColor(
                banner.backgroundColor.toColorInt()
            )

            // Optional: button click
            btnBannerAction.setOnClickListener {
                // TODO: Handle banner click
            }
        }
    }

    override fun getItemCount(): Int {
        // Show up to 4 banners
        return minOf(bannerList.size, 4)
    }
}