package com.sierra.inventra.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data

public class PurchaseOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-incrementing strategy
    @Column(name = "po_number")
    private int poNumber;


    private int supId;

    @Column(name = "item_code")
    private int itemCode;

    private int quantity;
    private int rate;
    private int totalAmount;
    private Date date;

    private String status;
    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "PENDING";  // Default status when order is created
        }
    }

}
