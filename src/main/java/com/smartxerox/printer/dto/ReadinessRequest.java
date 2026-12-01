package com.smartxerox.printer.dto;

import com.smartxerox.printer.enums.PaperSize;
import com.smartxerox.printer.enums.PrintSides;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
public record ReadinessRequest(@Min(1) @Max(500) int pages, @Min(1) @Max(1000) int copies,
                              @NotNull PaperSize paperSize, @NotNull PrintSides sides, boolean color) {}
