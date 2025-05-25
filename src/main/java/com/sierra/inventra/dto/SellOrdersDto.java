package com.sierra.inventra.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class SellOrdersDto {
    private Integer soNumber;
    private CustomerDto customer;
    private StockDto itemCode;
    private Integer quantity;
    private Double rate;
    private Double totalAmount;
    private LocalDate orderDate;
    private String status;
    private String itemDisplay;
    private String itemSelection;
    private LocalDate date;

    // Customer fields
    private int cusVat;
    private String cusName;
    private String cusAddress;
    private String cusEmail;
    private String cusAccountNumber;
    private String cusAccountBranch;

    // Stocks fields
    private String itemName;
    private int maxStock;
    private int inStock;
}