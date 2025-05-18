package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;  // Changed from LocalDateTime to LocalDate
import java.time.format.DateTimeFormatter;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderDto {
    private Integer poNumber;

    private SupplierDto supplier; // New supplier DTO



    private String itemCode;
    private String itemName;
    private Integer quantity;
    private Double rate;
    private Double totalAmount;
    private LocalDate orderDate;  // Changed to LocalDate since we're tracking dates, not timestamps
    private String status;
    // Proper error message handling
    @Setter
    private String errorMessage;  // Added proper field instead of empty setter

    // Date formatter for consistent formatting
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Proper implementation of setter methods
    @Setter
    private String itemDisplay;  // For table display (e.g., "A001 - AA")
    private String itemSelection; // For form selection (e.g., "A001|AA")

    // Additional methods for date handling
    public String getFormattedOrderDate() {
        return orderDate != null ? orderDate.format(DATE_FORMATTER) : null;
    }

    public void setFormattedOrderDate(String dateString) {
        this.orderDate = dateString != null ? LocalDate.parse(dateString, DATE_FORMATTER) : null;
    }

    public void setItemSelection(String selection) {
        this.itemSelection = selection;
        if (selection != null && selection.contains("|")) {
            String[] parts = selection.split("\\|");
            this.itemCode = parts[0].trim();
            this.itemName = parts.length > 1 ? parts[1].trim() : "";
        }
    }

    // Helper method to get the display format
    public String getItemDisplay() {
        if (itemDisplay == null && itemCode != null && itemName != null) {
            return itemCode + " - " + itemName;
        }
        return itemDisplay;
    }

    // Helper method to get the selection format
    public String getItemSelection() {
        if (itemSelection == null && itemCode != null && itemName != null) {
            return itemCode + "|" + itemName;
        }
        return itemSelection;
    }



}

