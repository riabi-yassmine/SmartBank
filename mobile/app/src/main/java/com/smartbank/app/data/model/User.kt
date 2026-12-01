package com.smartbank.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class User(@PrimaryKey val id: Long, val nom: String, val email: String, val role: String, val token: String)
