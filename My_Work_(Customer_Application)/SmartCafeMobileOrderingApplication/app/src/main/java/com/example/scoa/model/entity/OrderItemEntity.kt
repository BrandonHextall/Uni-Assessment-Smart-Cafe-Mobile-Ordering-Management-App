package com.example.scoa.model.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "order_items",
    indices = [Index(value = ["orderID", "productID"], unique = true)]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true)
    val orderItemID: Int = 0,
    @ColumnInfo("orderID")
    val orderID: Int,
    @ColumnInfo("productID")
    val productID: Int,
    @ColumnInfo("quantity")
    val quantity: Int = 0,
    @ColumnInfo("price")
    val price: Double = 0.0
)