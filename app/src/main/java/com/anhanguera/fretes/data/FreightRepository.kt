package com.anhanguera.fretes.data

import kotlinx.coroutines.flow.Flow

class FreightRepository(private val dao: FreightDao) {
    fun getAll(): Flow<List<Freight>> = dao.getAll()
    fun getByStatus(status: String): Flow<List<Freight>> = dao.getByStatus(status)
    fun getById(id: Long): Flow<Freight?> = dao.getById(id)
    suspend fun insert(freight: Freight): Long = dao.insert(freight)
    suspend fun update(freight: Freight) = dao.update(freight)
    suspend fun deleteById(id: Long) = dao.deleteById(id)
    fun getTodayEarnings(startMillis: Long, endMillis: Long): Flow<Double> = dao.getTodayEarnings(startMillis, endMillis)
    fun getCountByStatus(status: String): Flow<Int> = dao.getCountByStatus(status)
}