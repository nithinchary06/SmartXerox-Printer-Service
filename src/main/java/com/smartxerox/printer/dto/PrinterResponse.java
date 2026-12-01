package com.smartxerox.printer.dto;

import com.smartxerox.printer.enums.PrinterStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public record PrinterResponse(UUID printerId, UUID shopId, String name, String model, PrinterStatus status,
                             boolean colorSupported, boolean duplexSupported, List<String> supportedPaperSizes,
                             Instant createdAt, Instant updatedAt) {}
