package com.sierra.inventra.model;



import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data

public class RejectOrders {

    @Id
    private int poNumber; // same ID
    private String status;

    private String supName;
    private String itemName;
    private int quantity;
    private int rate;
    private int totalAmount;

    private String rejectedBy;
    private String reason;

}

