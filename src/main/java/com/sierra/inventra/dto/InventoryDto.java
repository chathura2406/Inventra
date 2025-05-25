package com.sierra.inventra.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class InventoryDto {


//    inventory table
    private int inventoryId;
    private int itemCode;
    private int poNumber;
    private int soNumber;
    private String type;
    private String date;

//    order table
    private int quantity;

    //Stock table
    private String itemName;

    //supplier table
    private String supName;

    //customer table
    private String cusName;


}
