package com.sierra.inventra.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class SellOrderDto {
    private Integer soNumber;
    private CustomerDto customer;
    private int itemCode;
    private String itemName;
    private Integer quantity;
    private Double rate;
    private Double totalAmount;
    private LocalDate orderDate;
    private String status;
    private String itemDisplay;
    private String itemSelection;
}