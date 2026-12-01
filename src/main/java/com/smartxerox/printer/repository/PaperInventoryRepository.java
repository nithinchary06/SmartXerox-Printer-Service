package com.smartxerox.printer.repository;
import com.smartxerox.printer.entity.PaperInventory;
import com.smartxerox.printer.enums.PaperSize;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface PaperInventoryRepository extends JpaRepository<PaperInventory, UUID> { Optional<PaperInventory> findByPrinterIdAndPaperSize(UUID printerId, PaperSize paperSize); }
