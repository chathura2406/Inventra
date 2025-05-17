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
    private int cusId;
    private int itemCode;
    private int quantity;
    private int rate;
    private int totalAmount;
    private Date date;
    private String decision;
}