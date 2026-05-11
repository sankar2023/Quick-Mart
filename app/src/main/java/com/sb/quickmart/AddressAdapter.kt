package com.sb.quickmart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sb.quickmart.databinding.ItemAddressCardBinding

class AddressAdapter(
    private val addressList: MutableList<AddressEntity>,
    private val listener: AddressActionListener
) : RecyclerView.Adapter<AddressAdapter.AddressViewHolder>() {

    interface AddressActionListener {
        fun onSetDefault(address: AddressEntity)
        fun onEdit(address: AddressEntity)
        fun onDelete(address: AddressEntity)
    }

    inner class AddressViewHolder(
        val binding: ItemAddressCardBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AddressViewHolder {
        val binding = ItemAddressCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AddressViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: AddressViewHolder,
        position: Int
    ) {
        val address = addressList[position]

        with(holder.binding) {

            // Title
            tvAddressTitle.text = address.title

            // Address lines
            tvAddressLine1.text = address.addressLine1
            tvAddressLine2.text = address.addressLine2

            // Default badge
            tvDefaultLabel.visibility =
                if (address.isDefault) View.VISIBLE else View.GONE

            // Set Default button visibility
            btnSetDefault.visibility =
                if (address.isDefault) View.GONE else View.VISIBLE

            // Click listeners
            btnSetDefault.setOnClickListener {
                listener.onSetDefault(address)
            }

            btnEditAddress.setOnClickListener {
                listener.onEdit(address)
            }

            btnDelete.setOnClickListener {
                listener.onDelete(address)
            }
        }
    }

    override fun getItemCount(): Int = addressList.size

    fun submitList(newList: List<AddressEntity>) {
        addressList.clear()
        addressList.addAll(newList)
        notifyDataSetChanged()
    }
}