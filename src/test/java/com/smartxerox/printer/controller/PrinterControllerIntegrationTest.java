package com.smartxerox.printer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartxerox.printer.dto.PrinterResponse;
import com.smartxerox.printer.dto.RegisterPrinterRequest;
import com.smartxerox.printer.dto.ReadinessRequest;
import com.smartxerox.printer.dto.RefillRequest;
import com.smartxerox.printer.dto.ConsumeRequest;
import com.smartxerox.printer.enums.PaperSize;
import com.smartxerox.printer.enums.PrintSides;
import com.smartxerox.printer.enums.PrinterStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PrinterControllerIntegrationTest {
    private static final String KEY = "test-printer-key";
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void healthIsPublic() throws Exception { mvc.perform(get("/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP")); }

    @Test
    void printerRegistrationRequiresAdminAndStartsOffline() throws Exception {
        RegisterPrinterRequest request = registration(UUID.randomUUID());
        mvc.perform(post("/api/v1/printers").contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
        PrinterResponse printer = createPrinter(request);
        assertEquals(PrinterStatus.OFFLINE, printer.status());
        mvc.perform(get("/api/v1/printers/" + printer.printerId() + "/inventory").param("paperSize", "A4"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stockSheets").value(0));
    }

    @Test
    void readinessChecksStatusCapabilitiesAndPaper() throws Exception {
        PrinterResponse printer = createPrinter(registration(UUID.randomUUID()));
        refill(printer.printerId(), "A4", 100, "refill-ready");
        updateStatus(printer.printerId(), "ONLINE");
        ReadinessRequest readyRequest = new ReadinessRequest(20, 2, PaperSize.A4, PrintSides.DUPLEX, false);
        mvc.perform(post("/api/v1/printers/" + printer.printerId() + "/readiness")
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(readyRequest)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ready").value(true))
                .andExpect(jsonPath("$.sheetsRequired").value(20)).andExpect(jsonPath("$.availableSheets").value(100));

        ReadinessRequest colorRequest = new ReadinessRequest(1, 1, PaperSize.A4, PrintSides.SIMPLEX, true);
        mvc.perform(post("/api/v1/printers/" + printer.printerId() + "/readiness")
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(colorRequest)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ready").value(false))
                .andExpect(jsonPath("$.reasons[0]").value("Color printing is unsupported"));

        updateStatus(printer.printerId(), "OFFLINE");
        mvc.perform(post("/api/v1/printers/" + printer.printerId() + "/readiness")
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(readyRequest)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ready").value(false));
    }

    @Test
    void refillIsIdempotentAndConsumeUsesDuplexSheetFormula() throws Exception {
        PrinterResponse printer = createPrinter(registration(UUID.randomUUID()));
        updateStatus(printer.printerId(), "ONLINE");
        refill(printer.printerId(), "A4", 100, "refill-100");
        String consumeJson = mapper.writeValueAsString(new ConsumeRequest(UUID.randomUUID(), 5, 2, PaperSize.A4,
                PrintSides.DUPLEX, false, "job-consume-1", "shopkeeper"));
        String first = mvc.perform(post("/api/v1/printers/" + printer.printerId() + "/inventory/consume")
                .header("X-Printer-Admin-Key", KEY).contentType(MediaType.APPLICATION_JSON).content(consumeJson))
                .andExpect(status().isOk()).andExpect(jsonPath("$.quantityDelta").value(-6))
                .andExpect(jsonPath("$.currentStock").value(94)).andReturn().getResponse().getContentAsString();
        String second = mvc.perform(post("/api/v1/printers/" + printer.printerId() + "/inventory/consume")
                .header("X-Printer-Admin-Key", KEY).contentType(MediaType.APPLICATION_JSON).content(consumeJson))
                .andExpect(status().isOk()).andExpect(jsonPath("$.currentStock").value(94))
                .andReturn().getResponse().getContentAsString();
        assertEquals(mapper.readTree(first).get("adjustmentId").asText(), mapper.readTree(second).get("adjustmentId").asText());
        mvc.perform(get("/api/v1/printers/" + printer.printerId() + "/inventory").param("paperSize", "A4"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stockSheets").value(94));
    }

    @Test
    void insufficientStockBlocksConsumptionWithoutNegativeInventory() throws Exception {
        PrinterResponse printer = createPrinter(registration(UUID.randomUUID()));
        updateStatus(printer.printerId(), "ONLINE");
        refill(printer.printerId(), "A4", 4, "refill-low");
        ConsumeRequest request = new ConsumeRequest(UUID.randomUUID(), 10, 1, PaperSize.A4, PrintSides.DUPLEX,
                false, "job-shortage", "shopkeeper");
        mvc.perform(post("/api/v1/printers/" + printer.printerId() + "/inventory/consume")
                .header("X-Printer-Admin-Key", KEY).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/v1/printers/" + printer.printerId() + "/inventory").param("paperSize", "A4"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stockSheets").value(4));
    }

    @Test
    void refillIdempotencyPreventsDoubleStockAndRejectsChangedPayload() throws Exception {
        PrinterResponse printer = createPrinter(registration(UUID.randomUUID()));
        refill(printer.printerId(), "A4", 20, "same-refill-key");
        refill(printer.printerId(), "A4", 20, "same-refill-key");
        mvc.perform(get("/api/v1/printers/" + printer.printerId() + "/inventory").param("paperSize", "A4"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stockSheets").value(20));
        RefillRequest changed = new RefillRequest(PaperSize.A4, 25, 10, "same-refill-key", "shopkeeper", "Changed quantity");
        mvc.perform(post("/api/v1/printers/" + printer.printerId() + "/inventory/refill")
                .header("X-Printer-Admin-Key", KEY).contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(changed)))
                .andExpect(status().isConflict());
    }

    @Test
    void unsupportedPaperSizeBlocksReadiness() throws Exception {
        RegisterPrinterRequest request = new RegisterPrinterRequest(UUID.randomUUID(), "A4 only", "Test model", true, true, List.of(PaperSize.A4));
        PrinterResponse printer = createPrinter(request);
        updateStatus(printer.printerId(), "ONLINE");
        refill(printer.printerId(), "A4", 50, "refill-a4-only");
        ReadinessRequest a3 = new ReadinessRequest(1, 1, PaperSize.A3, PrintSides.SIMPLEX, false);
        mvc.perform(post("/api/v1/printers/" + printer.printerId() + "/readiness")
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(a3)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.ready").value(false))
                .andExpect(jsonPath("$.reasons[0]").value("Paper size is unsupported"));
    }

    @Test
    void shopPrinterListRequiresAdminKey() throws Exception {
        UUID shopId = UUID.randomUUID(); createPrinter(registration(shopId));
        mvc.perform(get("/api/v1/printers/shop/" + shopId)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/printers/shop/" + shopId).header("X-Printer-Admin-Key", KEY))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].shopId").value(shopId.toString()));
    }

    private RegisterPrinterRequest registration(UUID shopId) {
        return new RegisterPrinterRequest(shopId, "Front Desk Printer", "HP LaserJet Test", false, true, List.of(PaperSize.A4, PaperSize.A3));
    }
    private PrinterResponse createPrinter(RegisterPrinterRequest request) throws Exception {
        String body = mvc.perform(post("/api/v1/printers").header("X-Printer-Admin-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return mapper.readValue(body, PrinterResponse.class);
    }
    private void refill(UUID id, String size, int sheets, String key) throws Exception {
        RefillRequest request = new RefillRequest(PaperSize.valueOf(size), sheets, 10, key, "shopkeeper", "Physical refill");
        mvc.perform(post("/api/v1/printers/" + id + "/inventory/refill").header("X-Printer-Admin-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
    private void updateStatus(UUID id, String status) throws Exception {
        mvc.perform(patch("/api/v1/printers/" + id + "/status").header("X-Printer-Admin-Key", KEY)
                .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"" + status + "\"}"))
                .andExpect(status().isOk());
    }
}
