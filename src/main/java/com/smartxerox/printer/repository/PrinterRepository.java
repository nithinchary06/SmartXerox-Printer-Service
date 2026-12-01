package com.smartxerox.printer.repository;
import com.smartxerox.printer.entity.PrinterRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface PrinterRepository extends JpaRepository<PrinterRecord, UUID> { List<PrinterRecord> findByShopIdOrderByCreatedAtDesc(UUID shopId); }
