package com.smartxerox.printer.dto;

import com.smartxerox.printer.enums.PaperSize;
import com.smartxerox.printer.enums.PrintSides;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
public record ConsumeRequest(@NotNull UUID orderId, @Min(1) @Max(500) int pages,
                            @Min(1) @Max(1000) int copies, @NotNull PaperSize paperSize,
                            @NotNull PrintSides sides, boolean color, @NotBlank @Size(max=100) String idempotencyKey,
                            @NotBlank @Size(max=150) String actor) {}
