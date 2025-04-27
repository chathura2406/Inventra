package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {
    private Integer poNumber;
    private String supName;
    private String supAddress;
    private Integer supVAT;
    private String itemCode;
    private String itemName;
    private Integer quantity;
    private Double rate;
    private Double totalAmount;
    private LocalDateTime orderDate;
    private String status;

    // Proper implementation of setter methods
    // Additional fields for frontend handling
    @Setter
    private String itemDisplay;  // For table display (e.g., "A001 - AA")
    private String itemSelection; // For form selection (e.g., "A001|AA")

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

    public void setErrorMessage(String s) {
    }
}
