package com.sb.quickmart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    private lateinit var cardOrders: View
    private lateinit var cardAddresses: View

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_profile,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        cardOrders = view.findViewById(R.id.cardOrders)
        cardAddresses = view.findViewById(R.id.cardAddresses)

        // Open Order History Fragment
        cardOrders.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(
                    R.id.homeFragmentContainer,
                    OrderHistoryFragment()
                )
                .addToBackStack(null)
                .commit()
        }

        // Open Address Fragment
        cardAddresses.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(
                    R.id.homeFragmentContainer,
                    AddressFragment()
                )
                .addToBackStack(null)
                .commit()
        }
    }
}