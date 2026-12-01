package com.example.gallery.controller;

import com.example.gallery.models.UserRole;

public record UserRequest(
        Long id,
        String username,
        String email,
        String password,
        UserRole role,
        String fullName,
        String specialization
) {}