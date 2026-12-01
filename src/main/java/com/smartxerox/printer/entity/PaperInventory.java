package com.smartxerox.printer.entity;

import com.smartxerox.printer.enums.PaperSize;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "paper_inventory", uniqueConstraints = @UniqueConstraint(name = "uk_printer_paper", columnNames = {"printer_id", "paper_size"}))
public class PaperInventory {
    @Id private UUID id;
    @Column(nullable = false) private UUID printerId;
    @Enumerated(EnumType.STRING) @Column(name = "paper_size", nullable = false, length = 8) private PaperSize paperSize;
    @Column(nullable = false) private int stockSheets;
    @Column(nullable = false) private int lowStockThreshold;
    @Column(nullable = false) private Instant updatedAt;
    @PrePersist @PreUpdate void updateDate() { updatedAt = Instant.now(); }
    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getPrinterId() { return printerId; } public void setPrinterId(UUID printerId) { this.printerId = printerId; }
    public PaperSize getPaperSize() { return paperSize; } public void setPaperSize(PaperSize paperSize) { this.paperSize = paperSize; }
    public int getStockSheets() { return stockSheets; } public void setStockSheets(int stockSheets) { this.stockSheets = stockSheets; }
    public int getLowStockThreshold() { return lowStockThreshold; } public void setLowStockThreshold(int value) { lowStockThreshold = value; }
    public Instant getUpdatedAt() { return updatedAt; }
}
