package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class PurchaseOrdersDto {

    private int poNumber;
    private int supId;
    private int itemCode;
    private int quantity;
    private int rate;
    private int totalAmount;
    private Date date;
    private String decision;
}