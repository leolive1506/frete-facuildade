package com.anhanguera.fretes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FreightDao {
    @Query("SELECT * FROM freight ORDER BY id DESC")
    fun getAll(): Flow<List<Freight>>

    @Query("SELECT * FROM freight WHERE status = :status ORDER BY id DESC")
    fun getByStatus(status: String): Flow<List<Freight>>

    @Query("SELECT * FROM freight WHERE id = :id LIMIT 1")
    fun getById(id: Long): Flow<Freight?>

    @Insert
    suspend fun insert(freight: Freight): Long

    @Update
    suspend fun update(freight: Freight)

    @Query("DELETE FROM freight WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        "SELECT COALESCE(SUM(value), 0) FROM freight WHERE status = 'Completed' AND completionDate BETWEEN :startMillis AND :endMillis"
    )
    fun getTodayEarnings(startMillis: Long, endMillis: Long): Flow<Double>

    @Query("SELECT COUNT(*) FROM freight WHERE status = :status")
    fun getCountByStatus(status: String): Flow<Int>
}