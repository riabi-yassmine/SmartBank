package com.smartbank.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "transactions")
data class BankTransaction(
    @PrimaryKey val id: Long,
    val accountId: Long,
    val date: String,
    val amount: Double,
    val type: String,
    @SerializedName("categoryName") val category: String,
    val description: String?,
    // US25 : alerte IA « à vérifier » (jamais une confirmation de fraude)
    val suspicious: Boolean = false,
    val anomalyReason: String? = null
)
