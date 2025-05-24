package com.sierra.inventra.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data

public class PurchaseOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-incrementing strategy
    private int poNumber;


    @ManyToOne
    @JoinColumn(name = "supVat", referencedColumnName = "supVat")
    private Supplier supplier;

    @ManyToOne
    @JoinColumn(name = "itemCode", referencedColumnName = "itemCode")
    private Stocks itemCode;


    private int quantity;
    private int rate;
    private int totalAmount;
    private LocalDate date;


    private String status;
    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "PENDING";  // Default status when order is created
        }
    }


}