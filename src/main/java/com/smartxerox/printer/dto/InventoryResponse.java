package com.smartxerox.printer.dto;

import com.smartxerox.printer.enums.PaperSize;
import java.time.Instant;
import java.util.UUID;
public record InventoryResponse(UUID printerId, PaperSize paperSize, int stockSheets,
                               int lowStockThreshold, boolean lowStock, Instant updatedAt) {}
