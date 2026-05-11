package com.sb.quickmart

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface AddressDao {

    // =========================================================
    // READ
    // =========================================================

    @Query("""
        SELECT * FROM addresses
        ORDER BY isDefault DESC, createdAt DESC
    """)
    fun getAllAddresses(): LiveData<List<AddressEntity>>

    @Query("""
        SELECT * FROM addresses
        WHERE isDefault = 1
        LIMIT 1
    """)
    suspend fun getDefaultAddress(): AddressEntity?

    @Query("""
        SELECT * FROM addresses
        WHERE id = :addressId
        LIMIT 1
    """)
    suspend fun getAddressById(addressId: Int): AddressEntity?

    @Query("""
        SELECT COUNT(*) FROM addresses
    """)
    suspend fun getAddressCount(): Int

    // =========================================================
    // INSERT / UPDATE / DELETE
    // =========================================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: AddressEntity): Long

    @Update
    suspend fun updateAddress(address: AddressEntity)

    @Delete
    suspend fun deleteAddress(address: AddressEntity)

    @Query("""
        DELETE FROM addresses
        WHERE id = :addressId
    """)
    suspend fun deleteAddressById(addressId: Int)

    // =========================================================
    // DEFAULT ADDRESS MANAGEMENT
    // =========================================================

    @Query("""
        UPDATE addresses
        SET isDefault = 0
    """)
    suspend fun clearDefaultAddress()

    @Query("""
        UPDATE addresses
        SET isDefault = 1
        WHERE id = :addressId
    """)
    suspend fun markAsDefault(addressId: Int)
}