package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate; // Changed from LocalDateTime to LocalDate
import java.time.format.DateTimeFormatter;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderDto {

    private SupplierDto supplier; // New supplier DTO

    // purchase order table
    private int poNumber;
    private int supVat;
    private StockDto itemCode;

    private int quantity;
    private double rate;
    private double totalAmount;
    private LocalDate date;
    private String status;

    // sell order table
    private int soNumber;
    private int cusVat;

    // ConfirmOrder table
    private String type;

    // supplier table
    private String supName;
    private String supAddress;
    private String supEmail;
    private String supAccountNumber;
    private String supAccountBranch;

    // item table
    private String itemName;

    // customer table
    private String cusName;
    private String cusAddress;
    private String cusEmail;
    private String cusAccountNumber;
    private String cusAccountBranch;

    //item table
    private int maxStock;
    private int inStock;

    // Proper error message handling
    @Setter
    private String errorMessage; // Added proper field instead of empty setter

    // Date formatter for consistent formatting
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Proper implementation of setter methods
    @Setter
    private String itemDisplay; // For table display (e.g., "A001 - AA")
    private String itemSelection; // For form selection (e.g., "A001|AA")

    // public void setItemSelection(String selection) {
    // this.itemSelection = selection;
    // if (selection != null && selection.contains("|")) {
    // String[] parts = selection.split("\\|");
    // this.itemCode = parts[0].trim();
    // this.itemName = parts.length > 1 ? parts[1].trim() : "";
    // }
    // }

}
