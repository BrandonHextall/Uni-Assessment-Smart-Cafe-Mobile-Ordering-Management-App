package com.example.scoa.model.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity (
    @PrimaryKey(autoGenerate = true)
    val orderID: Int = 0,
    val userID: Int,
    val orderDate: Long,
    val orderTotal: Double,
    val orderStatus: String = "Preparing" // Preparing, packing, delivering, delivered
)