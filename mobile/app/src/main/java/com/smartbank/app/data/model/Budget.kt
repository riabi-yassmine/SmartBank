package com.smartbank.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey val id: Long,
    val categoryId: Long,
    @SerializedName("categoryName") val category: String,
    val amount: Double,
    val month: String,
    val spent: Double = 0.0,
    val remaining: Double = 0.0,
    val percent: Double = 0.0,
    val level: String = "OK"
)
