package com.amber.gkamber.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
public record LicenseRenewRequest(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate newExpiry,
        String secret
) {}
