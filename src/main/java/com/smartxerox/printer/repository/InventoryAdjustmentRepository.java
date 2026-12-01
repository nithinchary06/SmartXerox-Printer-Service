package com.smartxerox.printer.repository;
import com.smartxerox.printer.entity.InventoryAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface InventoryAdjustmentRepository extends JpaRepository<InventoryAdjustment, UUID> { Optional<InventoryAdjustment> findByIdempotencyKey(String key); }
