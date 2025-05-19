package com.sierra.inventra.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ConfirmOrdersDto {

    //ConfirmOrder table
    private int confirmedId;
    private int poNumber;
    private int soNumber;
    private int discount;
    private String type;
    private LocalDate date;

    //PurchaseOrders table
    private String supName;
    private String itemName;
    private int quantity;
    private int rate;
    private int totalAmount;
}