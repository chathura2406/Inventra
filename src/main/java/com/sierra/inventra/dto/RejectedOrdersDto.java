package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class RejectedOrdersDto {

    private int rejectId;
    private int poNumber;
    private int soNumber;
    private Type type;
    private String rejectedBy;
    private String reason;

    public enum Type {
        PURCHASE,
        SELL
    }
}
