package com.sb.quickmart

import androidx.lifecycle.LiveData

class AddressRepository(
    private val addressDao: AddressDao
) {

    // =========================================================
    // READ
    // =========================================================

    fun getAllAddresses(): LiveData<List<AddressEntity>> {
        return addressDao.getAllAddresses()
    }

    suspend fun getDefaultAddress(): AddressEntity? {
        return addressDao.getDefaultAddress()
    }

    suspend fun getAddressById(addressId: Int): AddressEntity? {
        return addressDao.getAddressById(addressId)
    }

    suspend fun getAddressCount(): Int {
        return addressDao.getAddressCount()
    }

    // =========================================================
    // INSERT / UPDATE
    // =========================================================

    suspend fun saveAddress(address: AddressEntity) {
        val count = addressDao.getAddressCount()

        // First address becomes default automatically
        val finalAddress =
            if (count == 0) {
                address.copy(isDefault = true)
            } else {
                address
            }

        if (finalAddress.isDefault) {
            addressDao.clearDefaultAddress()
        }

        addressDao.insertAddress(finalAddress)
    }

    suspend fun updateAddress(address: AddressEntity) {
        if (address.isDefault) {
            addressDao.clearDefaultAddress()
        }
        addressDao.updateAddress(address)
    }

    // =========================================================
    // DELETE
    // =========================================================

    suspend fun deleteAddress(address: AddressEntity) {
        val wasDefault = address.isDefault

        addressDao.deleteAddress(address)

        // If deleted address was default,
        // make the newest remaining address default
        if (wasDefault) {
            val remaining = addressDao.getAllAddresses().value.orEmpty()
            if (remaining.isNotEmpty()) {
                setDefaultAddress(remaining.first().id)
            }
        }
    }

    suspend fun deleteAddressById(addressId: Int) {
        val address = addressDao.getAddressById(addressId) ?: return
        deleteAddress(address)
    }

    // =========================================================
    // DEFAULT ADDRESS
    // =========================================================

    suspend fun setDefaultAddress(addressId: Int) {
        addressDao.clearDefaultAddress()
        addressDao.markAsDefault(addressId)
    }
}