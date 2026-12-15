package com.smartbank.backend.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

// Page de résultats sérialisable de façon stable (au lieu de PageImpl)
public record PageDto<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <S, T> PageDto<T> of(Page<S> page, Function<S, T> mapper) {
        return new PageDto<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
