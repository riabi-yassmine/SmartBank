package com.smartbank.app.data.remote.dto

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val name: String, val email: String, val password: String, val acceptCgu: Boolean)
data class ConnectAccountRequest(val bankId: Long, val login: String, val password: String)
data class CreateBudgetRequest(val categoryId: Long, val month: String, val amount: Double)
data class UpdateBudgetRequest(val amount: Double)
data class ChangePasswordRequest(val currentPassword: String, val newPassword: String)
data class AuthResponse(val token: String, val user: UserDto)
data class UserDto(val id: Long, val name: String, val email: String, val role: String, val active: Boolean, val createdAt: String?)
