package com.smartbank.backend.controller;

import com.smartbank.backend.dto.BankDto;
import com.smartbank.backend.repository.BankRepository;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/banks")
public class BankController {

    private final BankRepository bankRepository;

    public BankController(BankRepository bankRepository) {
        this.bankRepository = bankRepository;
    }

    @GetMapping
    public List<BankDto> list() {
        return bankRepository.findAll(Sort.by("id")).stream().map(BankDto::from).toList();
    }
}