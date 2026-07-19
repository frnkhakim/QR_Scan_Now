package com.frankhakim.qrscannow.ui.theme

import androidx.room.*
import com.frankhakim.qrscannow.ScanEntity

@Dao
interface ScanDao {

    @Insert
    suspend fun insert(
        scan: ScanEntity
    )

    @Delete
    suspend fun delete(
        scan: ScanEntity
    )

    @Query(
        "SELECT * FROM scans ORDER BY timestamp DESC"
    )
    suspend fun getAll(): List<ScanEntity>
}