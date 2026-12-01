package com.smartxerox.printer.dto;

import com.smartxerox.printer.enums.PaperSize;
import com.smartxerox.printer.enums.PrintSides;
import com.smartxerox.printer.enums.PrinterStatus;
import java.util.List;
import java.util.UUID;
public record ReadinessResponse(UUID printerId, PrinterStatus printerStatus, boolean ready,
                               int sheetsRequired, int availableSheets, PaperSize paperSize,
                               PrintSides sides, boolean color, List<String> reasons) {}
