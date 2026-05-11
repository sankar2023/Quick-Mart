package com.sb.quickmart.Authentication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.sb.quickmart.R

class PhoneFragment : Fragment() {

    private lateinit var tilPhone: TextInputLayout
    private lateinit var etPhone: TextInputEditText
    private lateinit var btnGetOtp: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_phone, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize Views
        tilPhone = view.findViewById(R.id.tilPhone)
        etPhone = view.findViewById(R.id.etPhone)
        btnGetOtp = view.findViewById(R.id.btnGetOtp)

        // Button Click
        btnGetOtp.setOnClickListener {
            val phone = etPhone.text.toString().trim()

            if (isValidIndianPhoneNumber(phone)) {
                tilPhone.error = null

                // Open OTP Fragment and send phone number
                parentFragmentManager.beginTransaction()
                    .replace(
                        R.id.authFragmentContainer,
                        OtpFragment.newInstance(phone)
                    )
                    .addToBackStack(null)
                    .commit()

            } else {
                tilPhone.error = "Enter a valid 10-digit mobile number"
            }
        }
    }

    /**
     * Validates Indian mobile numbers:
     * - Exactly 10 digits
     * - First digit must be 6, 7, 8, or 9
     */
    private fun isValidIndianPhoneNumber(phone: String): Boolean {
        if (phone.length != 10) return false

        val firstDigit = phone.firstOrNull() ?: return false
        if (firstDigit !in listOf('6', '7', '8', '9')) return false

        return phone.all { it.isDigit() }
    }
}