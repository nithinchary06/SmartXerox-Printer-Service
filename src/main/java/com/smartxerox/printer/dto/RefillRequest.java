package com.smartxerox.printer.dto;

import com.smartxerox.printer.enums.PaperSize;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
public record RefillRequest(@NotNull PaperSize paperSize, @Min(1) int sheets,
                           @Min(0) int lowStockThreshold, @NotBlank @Size(max=100) String idempotencyKey,
                           @NotBlank @Size(max=150) String actor, @NotBlank @Size(max=255) String reason) {}
