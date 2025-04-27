package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class OrderDto {

    private int poNumber;
    private String supName;
    private String supAddress;
    private int supVAT;
    private int itemCode;
    private String itemName;
    private int quantity;
    private int rate;
    private int totalAmount;
    private LocalDate date;

}
