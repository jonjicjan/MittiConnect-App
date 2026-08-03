package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.JobEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WorkerEntity

@Database(
    entities = [
        JobEntity::class,
        WorkerEntity::class,
        TransactionEntity::class,
        NotificationEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MittiDatabase : RoomDatabase() {
    abstract fun mittiDao(): MittiDao

    companion object {
        @Volatile
        private var INSTANCE: MittiDatabase? = null

        fun getDatabase(context: Context): MittiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MittiDatabase::class.java,
                    "mitti_connect_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
