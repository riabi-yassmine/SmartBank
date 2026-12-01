package com.smartbank.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey val id: Long,
    val bankName: String,
    @SerializedName("maskedNumber") val accountNumber: String?,
    @SerializedName("name") val alias: String?,
    val balance: Double,
    val currency: String?
) { val displayName: String get() = alias?.takeIf { it.isNotBlank() } ?: bankName }
