package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class OrderDecisionDto {
    private int poNumber;
    private int soNumber;
    private orderType orderType;
    private String decision;
    private Date date;

    public enum orderType {
        P,
        S
    }
}