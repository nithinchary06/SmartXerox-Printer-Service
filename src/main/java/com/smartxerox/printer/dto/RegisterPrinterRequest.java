package com.smartxerox.printer.dto;

import com.smartxerox.printer.enums.PaperSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
public record RegisterPrinterRequest(@NotNull UUID shopId, @NotBlank @Size(max=100) String name,
                                    @NotBlank @Size(max=150) String model, boolean colorSupported,
                                    boolean duplexSupported, @NotEmpty List<PaperSize> supportedPaperSizes) {}
