package com.smartxerox.printer.dto;
import com.smartxerox.printer.enums.PrinterStatus;
import jakarta.validation.constraints.NotNull;
public record UpdatePrinterStatusRequest(@NotNull PrinterStatus status) {}
