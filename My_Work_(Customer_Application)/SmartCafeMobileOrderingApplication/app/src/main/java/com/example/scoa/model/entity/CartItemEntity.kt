package com.example.scoa.model.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "cart_items",
    foreignKeys = [
        ForeignKey(entity = CartEntity::class, parentColumns = ["cartID"], childColumns = ["cartID"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ProductEntity::class, parentColumns = ["productID"], childColumns = ["productID"], onDelete = ForeignKey.RESTRICT)
    ], indices = [Index(value = ["cartID", "productID"], unique = true), Index(value = ["productID"])])
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true)
    val cartItemID: Int = 0,
    @ColumnInfo("cartID")
    val cartID: Int,
    @ColumnInfo("productID")
    val productID: Int,
    @ColumnInfo("quantity")
    val quantity: Int = 0,
    @ColumnInfo("price")
    val price: Double = 0.0
)