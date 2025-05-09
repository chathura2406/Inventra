package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class RejectedOrdersDto {

    private int rejectid;
    private int poNumber;
    private int soNumber;
    private Type type;
    private String rejectedby;
    private String reason;

    public enum Type {
        PURCHASE,
        SELL
    }
}
