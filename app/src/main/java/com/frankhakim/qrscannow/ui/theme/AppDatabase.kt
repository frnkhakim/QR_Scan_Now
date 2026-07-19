package com.frankhakim.qrscannow.ui.theme

import androidx.room.Database
import androidx.room.RoomDatabase
import com.frankhakim.qrscannow.ScanEntity

@Database(
    entities = [ScanEntity::class],
    version = 1
)
abstract class AppDatabase :
    RoomDatabase() {

    abstract fun scanDao(): ScanDao
}