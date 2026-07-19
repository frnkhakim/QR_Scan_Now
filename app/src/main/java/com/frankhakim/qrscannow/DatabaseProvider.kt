package com.frankhakim.qrscannow

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var instance: ScanDatabase? = null

    fun getDatabase(context: Context): ScanDatabase {
        return instance ?: synchronized(this) {
            Room.databaseBuilder(
                context.applicationContext,
                ScanDatabase::class.java,
                "scan_database"
            ).build().also { instance = it }
        }
    }
}
