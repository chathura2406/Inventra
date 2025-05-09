package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class ConfirmedOrdersDto {
    private int confirmedid;
    private int poNumber;
    private int soNumber;
    private Date date;
    private int discount;
    private Type type;

    public enum Type {
        PURCHASE,
        SELL
    }
}