package com.smartxerox.printer.controller;

import com.smartxerox.printer.dto.*;
import com.smartxerox.printer.enums.PaperSize;
import com.smartxerox.printer.enums.PrinterStatus;
import com.smartxerox.printer.service.PrinterService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/printers")
public class PrinterController {
    private final PrinterService service;
    public PrinterController(PrinterService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<PrinterResponse> register(@Valid @RequestBody RegisterPrinterRequest request) {
        return ResponseEntity.status(201).body(service.register(request));
    }
    @GetMapping("/{printerId}") public PrinterResponse get(@PathVariable UUID printerId) { return service.get(printerId); }
    @GetMapping("/shop/{shopId}") public List<PrinterResponse> list(@PathVariable UUID shopId) { return service.listByShop(shopId); }
    @PatchMapping("/{printerId}/status")
    public PrinterResponse updateStatus(@PathVariable UUID printerId, @Valid @RequestBody UpdatePrinterStatusRequest request) {
        return service.updateStatus(printerId, request.status());
    }
    @GetMapping("/{printerId}/inventory")
    public InventoryResponse inventory(@PathVariable UUID printerId, @RequestParam PaperSize paperSize) {
        return service.getInventory(printerId, paperSize);
    }
    @PostMapping("/{printerId}/readiness")
    public ReadinessResponse readiness(@PathVariable UUID printerId, @Valid @RequestBody ReadinessRequest request) {
        return service.readiness(printerId, request);
    }
    @PostMapping("/{printerId}/inventory/refill")
    public AdjustmentResponse refill(@PathVariable UUID printerId, @Valid @RequestBody RefillRequest request) {
        return service.refill(printerId, request);
    }
    @PostMapping("/{printerId}/inventory/consume")
    public AdjustmentResponse consume(@PathVariable UUID printerId, @Valid @RequestBody ConsumeRequest request) {
        return service.consume(printerId, request);
    }
}
