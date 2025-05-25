package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class SellOrdersDto {
    private int soNumber;
    private String status;
    private int quantity;
    private int rate;
    private int totalAmount;
    private Date date;
    
    // Customer fields
    private int cusVat;
    private String cusName;
    private String cusAddress;
    private String cusEmail;
    private String cusAccountNumber;
    private String cusAccountBranch;
    
    // Stock fields
    private int itemCode;
    private String itemName;
    private int maxStock;
    private int inStock;
}