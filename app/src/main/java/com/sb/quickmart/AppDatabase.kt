package com.sb.quickmart

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sb.quickmart.room.CartDao

@Database(
    entities = [
        CartItem::class,
        AddressEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // =========================================================
    // DAOs
    // =========================================================

    abstract fun cartDao(): CartDao

    abstract fun addressDao(): AddressDao

    abstract fun orderDao(): OrderDao

    // =========================================================
    // Singleton
    // =========================================================
    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Returns singleton instance of Room database.
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quickmart_database"
                )
                    // During development, if schema changes,
                    // Room will recreate the database automatically.
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }

        /**
         * Optional helper to destroy singleton instance.
         */
        fun destroyInstance() {
            INSTANCE = null
        }
    }
}