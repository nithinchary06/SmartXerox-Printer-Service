package com.smartxerox.printer.dto;

import com.smartxerox.printer.enums.PaperSize;
import java.time.Instant;
import java.util.UUID;
public record AdjustmentResponse(UUID adjustmentId, UUID printerId, PaperSize paperSize,
                                int quantityDelta, String adjustmentType, UUID orderId,
                                String idempotencyKey, String actor, String reason,
                                int currentStock, Instant createdAt) {}
