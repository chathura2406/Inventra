package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class PurchaseOrdersDto {

    //Purchase Order table
    private int poNumber;
    private String status;
    private int quantity;
    private int rate;
    private int totalAmount;
    private Date date;

    //supplier table
    private int supVat;
    private String supName;
    private String supAddress;
    private String supEmail;
    private String supAccountNumber;
    private String supAccountBranch;

    //item table
    private int itemCode;
    private String itemName;
    private int maxStock;
    private int inStock;
}