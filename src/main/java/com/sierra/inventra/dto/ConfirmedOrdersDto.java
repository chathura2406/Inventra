package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ConfirmedOrdersDto {

    //ConfirmOrder Table
    private int confirmedId;
    private int poNumber;
    private int soNumber;
    private Date date;
    private int discount;
    private Type type;

    //PurchaseOrders table
    private String supName;
    private String itemName;
    private int quantity;
    private int rate;
    private int totalAmount;

    public enum Type {
        PURCHASE,
        SELL
    }
}