package com.smartbank.app.data.repository

import com.smartbank.app.data.model.Category
import com.smartbank.app.data.remote.ApiService
import com.smartbank.app.util.Resource
import com.smartbank.app.util.safeApiCall

class CategoryRepository(private val api: ApiService) {
    suspend fun getAll(): Resource<List<Category>> = safeApiCall { api.getCategories() }
}
