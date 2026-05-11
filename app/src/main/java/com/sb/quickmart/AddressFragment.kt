package com.sb.quickmart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class AddressFragment : Fragment(), AddressAdapter.AddressActionListener {

    private lateinit var recyclerAddresses: RecyclerView
    private lateinit var layoutNoAddress: LinearLayout
    private lateinit var btnAddAddress: MaterialButton

    private lateinit var adapter: AddressAdapter

    private lateinit var database: AppDatabase
    private lateinit var addressDao: AddressDao
    private lateinit var addressRepository: AddressRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_address,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        initDatabase()
        initViews(view)
        setupRecyclerView()
        setupClickListeners()
        observeAddresses()
    }

    // =========================================================
    // INITIALIZATION
    // =========================================================
    private fun initDatabase() {
        database = AppDatabase.getDatabase(requireContext())
        addressDao = database.addressDao()
        addressRepository = AddressRepository(addressDao)
    }

    private fun initViews(view: View) {
        recyclerAddresses = view.findViewById(R.id.recyclerAddresses)
        layoutNoAddress = view.findViewById(R.id.tvNoAddress)
        btnAddAddress = view.findViewById(R.id.btnAddAddress)
    }

    private fun setupRecyclerView() {
        adapter = AddressAdapter(
            mutableListOf(),
            this
        )

        recyclerAddresses.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerAddresses.adapter = adapter
        recyclerAddresses.setHasFixedSize(true)
    }

    private fun setupClickListeners() {
        btnAddAddress.setOnClickListener {
            openAddAddressFragment()
        }
    }

    // =========================================================
    // OBSERVE DATA
    // =========================================================
    private fun observeAddresses() {
        addressRepository.getAllAddresses()
            .observe(viewLifecycleOwner) { addresses ->

                adapter.submitList(addresses)

                if (addresses.isEmpty()) {
                    layoutNoAddress.visibility = View.VISIBLE
                    recyclerAddresses.visibility = View.GONE
                } else {
                    layoutNoAddress.visibility = View.GONE
                    recyclerAddresses.visibility = View.VISIBLE
                }
            }
    }

    // =========================================================
    // ADAPTER ACTIONS
    // =========================================================
    override fun onSetDefault(address: AddressEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            addressRepository.setDefaultAddress(address.id)
        }
    }

    override fun onEdit(address: AddressEntity) {
        val fragment = AddAddressFragment().apply {
            arguments = Bundle().apply {
                putInt("address_id", address.id)
            }
        }

        openFragment(fragment)
    }

    override fun onDelete(address: AddressEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            addressRepository.deleteAddress(address)
        }
    }

    // =========================================================
    // NAVIGATION
    // =========================================================
    private fun openAddAddressFragment() {
        openFragment(AddAddressFragment())
    }

    private fun openFragment(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.homeFragmentContainer,
                fragment
            )
            .addToBackStack(null)
            .commit()
    }
}