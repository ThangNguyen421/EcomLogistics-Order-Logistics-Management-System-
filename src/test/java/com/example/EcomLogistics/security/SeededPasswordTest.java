package com.example.EcomLogistics.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SeededPasswordTest {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void seededAdminPasswordShouldMatch() {
        String hash = "$2a$10$FqtNmTUIN7KAXq8QZ/xNzeu.m1HT5xrFoc7XSJHQoV2wzW0c8jLz.";
        assertTrue(encoder.matches("Admin@123", hash));
    }

    @Test
    void seededStaffPasswordShouldMatch() {
        String hash = "$2a$10$ysvxEw7xJqD/mjEQXvo0muNozRsW/Cc1lHXYk6oCOCIXsAvROu15m";
        assertTrue(encoder.matches("Staff@123", hash));
    }
}
