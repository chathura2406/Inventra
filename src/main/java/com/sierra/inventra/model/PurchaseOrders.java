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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int poNumber;

    @ManyToOne
    @JoinColumn(name = "supVat")
    private Supplier supplier;

    @ManyToOne
    @JoinColumn(name = "itemCode", referencedColumnName = "itemCode")
    private Stocks itemCode;

    private int quantity;
    private double rate;
    private double totalAmount;


    private LocalDate date;

    private String status;

    @PrePersist
    public void prePersist() {
        if (date == null) {
            date = LocalDate.now();
        }
        if (status == null) {
            status = "PENDING";
        }
    }


}