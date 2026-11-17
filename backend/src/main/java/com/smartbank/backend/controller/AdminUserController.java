package com.smartbank.backend.controller;

import com.smartbank.backend.dto.UserDto;
import com.smartbank.backend.dto.UserStatusRequest;
import com.smartbank.backend.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public List<UserDto> list(@RequestParam(required = false) String search) {
        return adminUserService.list(search);
    }

    @PatchMapping("/{id}/status")
    public UserDto setStatus(@PathVariable Long id, @Valid @RequestBody UserStatusRequest request) {
        return adminUserService.setActive(id, request.active());
    }
}