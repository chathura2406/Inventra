package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockDto {
    private int itemCode;
    private String itemName;
    private int maxStock;
    private int inStock;
}
