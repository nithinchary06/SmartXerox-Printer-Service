package com.smartxerox.printer.entity;

import com.smartxerox.printer.enums.PrinterStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "printers")
public class PrinterRecord {
    @Id private UUID id;
    @Column(nullable = false) private UUID shopId;
    @Column(nullable = false, length = 100) private String name;
    @Column(nullable = false, length = 150) private String model;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private PrinterStatus status;
    @Column(nullable = false) private boolean colorSupported;
    @Column(nullable = false) private boolean duplexSupported;
    @Column(name = "paper_sizes", nullable = false, length = 20) private String paperSizes;
    @Column(nullable = false, updatable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;
    @PrePersist void createDates() { Instant now = Instant.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void updateDate() { updatedAt = Instant.now(); }
    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getShopId() { return shopId; } public void setShopId(UUID shopId) { this.shopId = shopId; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getModel() { return model; } public void setModel(String model) { this.model = model; }
    public PrinterStatus getStatus() { return status; } public void setStatus(PrinterStatus status) { this.status = status; }
    public boolean isColorSupported() { return colorSupported; } public void setColorSupported(boolean value) { colorSupported = value; }
    public boolean isDuplexSupported() { return duplexSupported; } public void setDuplexSupported(boolean value) { duplexSupported = value; }
    public String getPaperSizes() { return paperSizes; } public void setPaperSizes(String paperSizes) { this.paperSizes = paperSizes; }
    public Instant getCreatedAt() { return createdAt; } public Instant getUpdatedAt() { return updatedAt; }
}
