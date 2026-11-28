package com.example.scoa.model.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "orders",
    foreignKeys = [ForeignKey(entity = UserEntity::class, parentColumns = ["userID"], childColumns = ["userID"], onDelete = ForeignKey.RESTRICT)],
    indices = [Index(value = ["userID"])]
)
data class OrderEntity (
    @PrimaryKey(autoGenerate = true)
    val orderID: Int = 0,
    @ColumnInfo("userID")
    val userID: Int,
    @ColumnInfo("orderDate")
    val orderDate: Long,
    @ColumnInfo("orderTotal")
    val orderTotal: Double,
    @ColumnInfo("orderStatus")
    val orderStatus: String = "Preparing", // Preparing, packing, delivering, delivered
    @ColumnInfo("deliveryAddress")
    val deliveryAddress: String
)