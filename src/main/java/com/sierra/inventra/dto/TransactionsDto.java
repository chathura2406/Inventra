package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionsDto {

          //    Transaction table

    private int txId;
    private int poNumber;
    private int soNumber;
    private String type;
    private LocalDate date;

           // PurchaseOrders table`
    private String supName;
    private String itemName;
    private int itemCode;
    private int quantity;
    private int totalAmount;

    //customer table
    private String cusName;
    private String cusAddress;
    private String cusEmail;
    private String cusAccountNumber;
    private String cusAccountBranch;



}