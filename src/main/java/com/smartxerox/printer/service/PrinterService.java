package com.smartxerox.printer.service;

import com.smartxerox.printer.dto.*;
import com.smartxerox.printer.entity.InventoryAdjustment;
import com.smartxerox.printer.entity.PaperInventory;
import com.smartxerox.printer.entity.PrinterRecord;
import com.smartxerox.printer.enums.PaperSize;
import com.smartxerox.printer.enums.PrintSides;
import com.smartxerox.printer.enums.PrinterStatus;
import com.smartxerox.printer.repository.InventoryAdjustmentRepository;
import com.smartxerox.printer.repository.PaperInventoryRepository;
import com.smartxerox.printer.repository.PrinterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PrinterService {
    private final PrinterRepository printers;
    private final PaperInventoryRepository inventory;
    private final InventoryAdjustmentRepository adjustments;

    public PrinterService(PrinterRepository printers, PaperInventoryRepository inventory, InventoryAdjustmentRepository adjustments) {
        this.printers = printers; this.inventory = inventory; this.adjustments = adjustments;
    }

    public PrinterResponse register(RegisterPrinterRequest request) {
        List<PaperSize> sizes = request.supportedPaperSizes().stream().distinct().toList();
        if (sizes.isEmpty()) throw new PrinterValidationException("At least one paper size must be supported");
        PrinterRecord printer = new PrinterRecord();
        printer.setId(UUID.randomUUID()); printer.setShopId(request.shopId());
        printer.setName(request.name().trim()); printer.setModel(request.model().trim());
        printer.setStatus(PrinterStatus.OFFLINE); printer.setColorSupported(request.colorSupported());
        printer.setDuplexSupported(request.duplexSupported()); printer.setPaperSizes(String.join(",", sizes.stream().map(Enum::name).toList()));
        PrinterRecord saved = printers.save(printer);
        for (PaperSize size : sizes) {
            PaperInventory stock = new PaperInventory(); stock.setId(UUID.randomUUID()); stock.setPrinterId(saved.getId());
            stock.setPaperSize(size); stock.setStockSheets(0); stock.setLowStockThreshold(100);
            inventory.save(stock);
        }
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PrinterResponse get(UUID id) { return toResponse(findPrinter(id)); }

    @Transactional(readOnly = true)
    public List<PrinterResponse> listByShop(UUID shopId) { return printers.findByShopIdOrderByCreatedAtDesc(shopId).stream().map(this::toResponse).toList(); }

    public PrinterResponse updateStatus(UUID id, PrinterStatus status) {
        PrinterRecord printer = findPrinter(id); printer.setStatus(status); return toResponse(printers.save(printer));
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventory(UUID printerId, PaperSize paperSize) {
        findPrinter(printerId);
        PaperInventory stock = inventory.findByPrinterIdAndPaperSize(printerId, paperSize).orElse(null);
        return stock == null ? new InventoryResponse(printerId, paperSize, 0, 100, true, null) : toInventoryResponse(stock);
    }

    @Transactional(readOnly = true)
    public ReadinessResponse readiness(UUID printerId, ReadinessRequest request) {
        PrinterRecord printer = findPrinter(printerId);
        int sheets = sheetsRequired(request.pages(), request.copies(), request.sides());
        PaperInventory stock = inventory.findByPrinterIdAndPaperSize(printerId, request.paperSize()).orElse(null);
        int available = stock == null ? 0 : stock.getStockSheets();
        List<String> reasons = new ArrayList<>();
        if (printer.getStatus() != PrinterStatus.ONLINE) reasons.add("Printer is not online");
        if (!supports(printer, request.paperSize())) reasons.add("Paper size is unsupported");
        if (request.color() && !printer.isColorSupported()) reasons.add("Color printing is unsupported");
        if (request.sides() == PrintSides.DUPLEX && !printer.isDuplexSupported()) reasons.add("Duplex printing is unsupported");
        if (available < sheets) reasons.add("Insufficient paper stock");
        return new ReadinessResponse(printerId, printer.getStatus(), reasons.isEmpty(), sheets, available,
                request.paperSize(), request.sides(), request.color(), List.copyOf(reasons));
    }

    public AdjustmentResponse refill(UUID printerId, RefillRequest request) {
        var existing = adjustments.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            InventoryAdjustment prior = existing.get();
            if (!prior.getPrinterId().equals(printerId) || !"REFILL".equals(prior.getAdjustmentType())
                    || !prior.getPaperSize().equals(request.paperSize().name()) || prior.getQuantityDelta() != request.sheets())
                throw new InventoryConflictException("Idempotency key was already used for another adjustment");
            return toAdjustmentResponse(prior);
        }
        PrinterRecord printer = findPrinter(printerId);
        if (!supports(printer, request.paperSize())) throw new PrinterValidationException("Printer does not support this paper size");
        PaperInventory stock = inventory.findByPrinterIdAndPaperSize(printerId, request.paperSize()).orElseGet(() -> newStock(printerId, request.paperSize()));
        if (stock.getStockSheets() > 10_000_000 - request.sheets()) throw new PrinterValidationException("Paper stock exceeds supported maximum");
        stock.setStockSheets(Math.addExact(stock.getStockSheets(), request.sheets()));
        stock.setLowStockThreshold(request.lowStockThreshold());
        PaperInventory savedStock = inventory.save(stock);
        InventoryAdjustment adjustment = newAdjustment(printerId, request.paperSize(), request.sheets(), "REFILL",
                null, request.idempotencyKey(), request.actor(), request.reason());
        adjustment = adjustments.save(adjustment);
        return toAdjustmentResponse(adjustment, savedStock.getStockSheets());
    }

    public AdjustmentResponse consume(UUID printerId, ConsumeRequest request) {
        int expectedSheets = sheetsRequired(request.pages(), request.copies(), request.sides());
        var existing = adjustments.findByIdempotencyKey(request.idempotencyKey());
        if (existing.isPresent()) {
            InventoryAdjustment prior = existing.get();
            if (!prior.getPrinterId().equals(printerId) || !"CONSUMPTION".equals(prior.getAdjustmentType())
                    || !request.orderId().equals(prior.getOrderId()) || !prior.getPaperSize().equals(request.paperSize().name())
                    || prior.getQuantityDelta() != -expectedSheets)
                throw new InventoryConflictException("Idempotency key was already used for another consumption");
            return toAdjustmentResponse(prior);
        }
        ReadinessResponse ready = readiness(printerId, new ReadinessRequest(request.pages(), request.copies(), request.paperSize(), request.sides(), request.color()));
        if (!ready.ready()) throw new InventoryConflictException(String.join("; ", ready.reasons()));
        PaperInventory stock = inventory.findByPrinterIdAndPaperSize(printerId, request.paperSize()).orElseThrow();
        int used = ready.sheetsRequired();
        if (used != expectedSheets) throw new IllegalStateException("Readiness sheet calculation mismatch");
        stock.setStockSheets(stock.getStockSheets() - used);
        PaperInventory savedStock = inventory.save(stock);
        InventoryAdjustment adjustment = newAdjustment(printerId, request.paperSize(), -used, "CONSUMPTION",
                request.orderId(), request.idempotencyKey(), request.actor(), "Print order paper consumption");
        adjustment = adjustments.save(adjustment);
        return toAdjustmentResponse(adjustment, savedStock.getStockSheets());
    }

    private int sheetsRequired(int pages, int copies, PrintSides sides) {
        if (pages < 1 || pages > 500 || copies < 1 || copies > 1000) throw new PrinterValidationException("Invalid pages or copies");
        int sheetsPerCopy = sides == PrintSides.DUPLEX ? (pages + 1) / 2 : pages;
        return Math.multiplyExact(sheetsPerCopy, copies);
    }
    private boolean supports(PrinterRecord printer, PaperSize size) { return List.of(printer.getPaperSizes().split(",")).contains(size.name()); }
    private PrinterRecord findPrinter(UUID id) { return printers.findById(id).orElseThrow(() -> new PrinterNotFoundException("Printer not found")); }
    private PaperInventory newStock(UUID printerId, PaperSize size) {
        PaperInventory stock = new PaperInventory(); stock.setId(UUID.randomUUID()); stock.setPrinterId(printerId);
        stock.setPaperSize(size); stock.setStockSheets(0); stock.setLowStockThreshold(100); return stock;
    }
    private InventoryAdjustment newAdjustment(UUID printerId, PaperSize size, int delta, String type, UUID orderId,
                                             String key, String actor, String reason) {
        InventoryAdjustment a = new InventoryAdjustment(); a.setId(UUID.randomUUID()); a.setPrinterId(printerId);
        a.setPaperSize(size.name()); a.setQuantityDelta(delta); a.setAdjustmentType(type); a.setOrderId(orderId);
        a.setIdempotencyKey(key); a.setActor(actor); a.setReason(reason); return a;
    }
    private PrinterResponse toResponse(PrinterRecord p) {
        return new PrinterResponse(p.getId(), p.getShopId(), p.getName(), p.getModel(), p.getStatus(),
                p.isColorSupported(), p.isDuplexSupported(), List.of(p.getPaperSizes().split(",")), p.getCreatedAt(), p.getUpdatedAt());
    }
    private InventoryResponse toInventoryResponse(PaperInventory stock) {
        return new InventoryResponse(stock.getPrinterId(), stock.getPaperSize(), stock.getStockSheets(),
                stock.getLowStockThreshold(), stock.getStockSheets() <= stock.getLowStockThreshold(), stock.getUpdatedAt());
    }
    private AdjustmentResponse toAdjustmentResponse(InventoryAdjustment a) {
        int current = inventory.findByPrinterIdAndPaperSize(a.getPrinterId(), PaperSize.valueOf(a.getPaperSize())).map(PaperInventory::getStockSheets).orElse(0);
        return toAdjustmentResponse(a, current);
    }
    private AdjustmentResponse toAdjustmentResponse(InventoryAdjustment a, int current) {
        return new AdjustmentResponse(a.getId(), a.getPrinterId(), PaperSize.valueOf(a.getPaperSize()), a.getQuantityDelta(),
                a.getAdjustmentType(), a.getOrderId(), a.getIdempotencyKey(), a.getActor(), a.getReason(), current, a.getCreatedAt());
    }
}
