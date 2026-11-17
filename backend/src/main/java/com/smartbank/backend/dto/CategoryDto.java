package com.smartbank.backend.dto;

import com.smartbank.backend.entity.Category;

public record CategoryDto(Long id, String name) {

    public static CategoryDto from(Category category) {
        return new CategoryDto(category.getId(), category.getName());
    }
}