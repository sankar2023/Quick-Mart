package com.sb.quickmart.Authentication

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.sb.quickmart.HomeActivity
import com.sb.quickmart.R

class OtpFragment : Fragment() {

    companion object {
        private const val ARG_PHONE = "phone"
        private const val CORRECT_OTP = "1234"

        private const val PREF_NAME = "QuickMartPrefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_PHONE = "user_phone"

        fun newInstance(phone: String): OtpFragment {
            val fragment = OtpFragment()
            val bundle = Bundle()
            bundle.putString(ARG_PHONE, phone)
            fragment.arguments = bundle
            return fragment
        }
    }

    private lateinit var ivBack: ImageView
    private lateinit var tvPhoneNumber: TextView
    private lateinit var btnVerify: MaterialButton

    private lateinit var etOtp1: EditText
    private lateinit var etOtp2: EditText
    private lateinit var etOtp3: EditText
    private lateinit var etOtp4: EditText

    private lateinit var sharedPreferences: SharedPreferences

    private var phoneNumber: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_otp, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences(
            PREF_NAME,
            android.content.Context.MODE_PRIVATE
        )

        // Initialize views
        initViews(view)

        // Get phone number from arguments
        phoneNumber = arguments?.getString(ARG_PHONE, "") ?: ""

        // Show phone number
        tvPhoneNumber.text = "+91 $phoneNumber"

        // Setup
        setupBackButton()
        setupOtpInputs()

        // Verify button
        btnVerify.setOnClickListener {
            verifyOtp()
        }
    }

    private fun initViews(view: View) {
        ivBack = view.findViewById(R.id.ivBack)
        tvPhoneNumber = view.findViewById(R.id.tvPhoneNumber)
        btnVerify = view.findViewById(R.id.btnVerify)

        etOtp1 = view.findViewById(R.id.etOtp1)
        etOtp2 = view.findViewById(R.id.etOtp2)
        etOtp3 = view.findViewById(R.id.etOtp3)
        etOtp4 = view.findViewById(R.id.etOtp4)
    }

    private fun setupBackButton() {
        ivBack.setOnClickListener {
            requireActivity()
                .supportFragmentManager
                .popBackStack()
        }
    }

    private fun setupOtpInputs() {
        val otpFields = listOf(etOtp1, etOtp2, etOtp3, etOtp4)

        // Change background on focus
        otpFields.forEach { editText ->
            editText.setOnFocusChangeListener { view, hasFocus ->
                view.background = ContextCompat.getDrawable(
                    requireContext(),
                    if (hasFocus) {
                        R.drawable.bg_otp_box_selected
                    } else {
                        R.drawable.bg_otp_box
                    }
                )
            }
        }

        // Auto move next
        addTextWatcher(etOtp1, etOtp2)
        addTextWatcher(etOtp2, etOtp3)
        addTextWatcher(etOtp3, etOtp4)
        addTextWatcher(etOtp4, null)

        // Backspace support
        setBackspaceListener(etOtp2, etOtp1)
        setBackspaceListener(etOtp3, etOtp2)
        setBackspaceListener(etOtp4, etOtp3)

        // Focus first field
        etOtp1.requestFocus()
    }

    private fun addTextWatcher(
        current: EditText,
        next: EditText?
    ) {
        current.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrEmpty()) {
                    next?.requestFocus()
                }
            }

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
            }
        })
    }

    private fun setBackspaceListener(
        current: EditText,
        previous: EditText
    ) {
        current.setOnKeyListener { _, keyCode, event ->
            if (
                keyCode == KeyEvent.KEYCODE_DEL &&
                event.action == KeyEvent.ACTION_DOWN &&
                current.text.isNullOrEmpty()
            ) {
                previous.requestFocus()
                previous.setSelection(previous.text?.length ?: 0)
                true
            } else {
                false
            }
        }
    }

    private fun verifyOtp() {
        val enteredOtp = buildString {
            append(etOtp1.text.toString())
            append(etOtp2.text.toString())
            append(etOtp3.text.toString())
            append(etOtp4.text.toString())
        }

        // Check all digits entered
        if (enteredOtp.length != 4) {
            Toast.makeText(
                requireContext(),
                "Please enter complete OTP",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Validate OTP
        if (enteredOtp == CORRECT_OTP) {

            // Save login state
            sharedPreferences.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USER_PHONE, phoneNumber)
                .apply()

            Toast.makeText(
                requireContext(),
                "OTP Verified Successfully",
                Toast.LENGTH_SHORT
            ).show()

            // Open HomeActivity
            val intent = Intent(requireContext(), HomeActivity::class.java)
            intent.putExtra("phone", phoneNumber)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            requireActivity().finish()

        } else {
            Toast.makeText(
                requireContext(),
                "Invalid OTP. Try Again",
                Toast.LENGTH_SHORT
            ).show()

            clearOtpFields()
        }
    }

    private fun clearOtpFields() {
        etOtp1.text?.clear()
        etOtp2.text?.clear()
        etOtp3.text?.clear()
        etOtp4.text?.clear()

        etOtp1.requestFocus()
    }
}