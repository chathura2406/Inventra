package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class RejectOrdersDto {

    private int poNumber; // same ID

    private String supName;
    private String itemName;
    private int quantity;
    private int rate;
    private int totalAmount;

    private String rejectedBy;
    private String reason;
}
