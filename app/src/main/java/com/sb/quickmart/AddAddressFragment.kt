package com.sb.quickmart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch
import kotlin.random.Random

class AddAddressFragment : Fragment() {

    // =========================================================
    // Views
    // =========================================================
    private lateinit var btnBack: ImageView
    private lateinit var btnSaveAddress: MaterialButton

    private lateinit var edtUserName: TextInputEditText
    private lateinit var edtPhone: TextInputEditText
    private lateinit var edtAddressLine1: TextInputEditText
    private lateinit var edtAddressLine2: TextInputEditText

    private lateinit var chipGroupAddressType: ChipGroup

    // =========================================================
    // Database
    // =========================================================
    private lateinit var database: AppDatabase
    private lateinit var repository: AddressRepository

    // =========================================================
    // Edit Mode
    // =========================================================
    private var addressId: Int = -1
    private var existingAddress: AddressEntity? = null

    // =========================================================
    // Lifecycle
    // =========================================================
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_add_address,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        addressId = arguments?.getInt("address_id", -1) ?: -1

        initDatabase()
        initViews(view)
        setupClickListeners()

        if (addressId != -1) {
            loadAddressForEdit()
        }
    }

    // =========================================================
    // Initialization
    // =========================================================
    private fun initDatabase() {
        database = AppDatabase.getDatabase(requireContext())
        repository = AddressRepository(database.addressDao())
    }

    private fun initViews(view: View) {
        btnBack = view.findViewById(R.id.btnBack)
        btnSaveAddress = view.findViewById(R.id.btnSaveAddress)

        edtUserName = view.findViewById(R.id.edtUserName)
        edtPhone = view.findViewById(R.id.edtPhone)
        edtAddressLine1 = view.findViewById(R.id.edtAddressLine1)
        edtAddressLine2 = view.findViewById(R.id.edtAddressLine2)

        chipGroupAddressType =
            view.findViewById(R.id.chipGroupAddressType)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnSaveAddress.setOnClickListener {
            saveAddress()
        }
    }

    // =========================================================
    // Load Existing Address
    // =========================================================
    private fun loadAddressForEdit() {
        viewLifecycleOwner.lifecycleScope.launch {
            existingAddress =
                repository.getAddressById(addressId)

            existingAddress?.let { address ->
                edtUserName.setText(address.fullName)
                edtPhone.setText(address.phoneNumber)
                edtAddressLine1.setText(address.addressLine1)
                edtAddressLine2.setText(address.addressLine2)

                when (address.title) {
                    "Home" -> chipGroupAddressType.check(R.id.chipHome)
                    "Work" -> chipGroupAddressType.check(R.id.chipWork)
                    else -> chipGroupAddressType.check(R.id.chipOther)
                }
            }
        }
    }

    // =========================================================
    // Save Address
    // =========================================================
    private fun saveAddress() {
        val fullName = edtUserName.text.toString().trim()
        val phone = edtPhone.text.toString().trim()
        val line1 = edtAddressLine1.text.toString().trim()
        val line2 = edtAddressLine2.text.toString().trim()

        // Validation
        if (fullName.isEmpty()) {
            showToast("Please enter full name")
            return
        }

        if (phone.length != 10) {
            showToast("Please enter valid phone number")
            return
        }

        if (line1.isEmpty()) {
            showToast("Please enter address line 1")
            return
        }

        // Get title
        val title = when (chipGroupAddressType.checkedChipId) {
            R.id.chipHome -> "Home"
            R.id.chipWork -> "Work"
            else -> "Other"
        }

        // Generate dummy coordinates
        val latitude = 26.7271 + Random.nextDouble(-0.01, 0.01)
        val longitude = 88.3953 + Random.nextDouble(-0.01, 0.01)

        viewLifecycleOwner.lifecycleScope.launch {

            val address = AddressEntity(
                id = if (addressId != -1) addressId else 0,
                title = title,
                fullName = fullName,
                phoneNumber = phone,
                addressLine1 = line1,
                addressLine2 = line2,
                latitude = latitude,
                longitude = longitude,
                isDefault = existingAddress?.isDefault == true,
                createdAt = existingAddress?.createdAt
                    ?: System.currentTimeMillis()
            )

            if (addressId != -1) {
                repository.updateAddress(address)
                showToast("Address updated successfully")
            } else {
                repository.saveAddress(address)
                showToast("Address saved successfully")
            }

            parentFragmentManager.popBackStack()
        }
    }

    // =========================================================
    // Utility
    // =========================================================
    private fun showToast(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}