package com.smartxerox.printer.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_adjustments", uniqueConstraints = @UniqueConstraint(name = "uk_inventory_adjustment_key", columnNames = "idempotency_key"))
public class InventoryAdjustment {
    @Id private UUID id;
    @Column(nullable = false) private UUID printerId;
    @Column(nullable = false, length = 8) private String paperSize;
    @Column(nullable = false) private int quantityDelta;
    @Column(nullable = false, length = 30) private String adjustmentType;
    @Column(length = 100) private UUID orderId;
    @Column(nullable = false, length = 100) private String idempotencyKey;
    @Column(nullable = false, length = 150) private String actor;
    @Column(nullable = false, length = 255) private String reason;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    @PrePersist void onCreate() { createdAt = Instant.now(); }
    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getPrinterId() { return printerId; } public void setPrinterId(UUID printerId) { this.printerId = printerId; }
    public String getPaperSize() { return paperSize; } public void setPaperSize(String paperSize) { this.paperSize = paperSize; }
    public int getQuantityDelta() { return quantityDelta; } public void setQuantityDelta(int value) { quantityDelta = value; }
    public String getAdjustmentType() { return adjustmentType; } public void setAdjustmentType(String value) { adjustmentType = value; }
    public UUID getOrderId() { return orderId; } public void setOrderId(UUID orderId) { this.orderId = orderId; }
    public String getIdempotencyKey() { return idempotencyKey; } public void setIdempotencyKey(String value) { idempotencyKey = value; }
    public String getActor() { return actor; } public void setActor(String actor) { this.actor = actor; }
    public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
    public Instant getCreatedAt() { return createdAt; }
}
