package com.anhanguera.fretes.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "freight")
data class Freight(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientName: String,
    val origin: String,
    val destination: String,
    val cargoDescription: String,
    val value: Double,
    val status: String,
    val completionDate: Long?
)