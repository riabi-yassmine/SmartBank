package com.smartbank.backend.service;

import com.smartbank.backend.entity.TransactionType;
import com.smartbank.backend.exception.ApiException;
import com.smartbank.backend.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// §A.10 : filtres du suivi des transactions par l'administrateur
class AdminTransactionServiceTest {

    private final TransactionRepository repository = mock(TransactionRepository.class);
    private final AdminTransactionService service = new AdminTransactionService(repository);

    @Test
    void passesFiltersAndLimitsPageSize() {
        when(repository.adminSearch(any(), any(), any(), any(), any(), any())).thenReturn(Page.empty());
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);

        service.search(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), "depense", "  ameni ", true, 2, 500);

        verify(repository).adminSearch(eq(LocalDate.of(2026, 1, 1)), eq(LocalDate.of(2026, 12, 31)),
                eq(TransactionType.DEPENSE), eq(true), eq("ameni"), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isEqualTo(2);
        assertThat(pageable.getValue().getPageSize()).isEqualTo(100);
    }

    @Test
    void rejectsInvalidTypeAndDateRange() {
        assertThatThrownBy(() -> service.search(null, null, "VIREMENT", null, null, 0, 20))
                .isInstanceOf(ApiException.class).hasMessageContaining("Type invalide");
        assertThatThrownBy(() -> service.search(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 1, 1), null, null, null, 0, 20))
                .isInstanceOf(ApiException.class).hasMessageContaining("date de début");
    }
}
