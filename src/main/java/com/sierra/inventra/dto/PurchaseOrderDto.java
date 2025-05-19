package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class PurchaseOrderDto {


    //purchase order table
    private int poNumber;
    private int supVAT;
    private int itemCode;
    private int quantity;
    private int rate;
    private int totalAmount;
    private LocalDate date;
    private String status;

    //supplier table
    private String supName;
    private String supAddress;
    private String supEmail;
    private String supAccountNumber;
    private String supAccountBranch;

    //item table
    private String itemName;

}
