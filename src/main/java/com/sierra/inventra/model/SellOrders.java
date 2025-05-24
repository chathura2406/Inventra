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

public class SellOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-incrementing strategy
    private int soNumber;


    @ManyToOne
    @JoinColumn(name = "cusVat", referencedColumnName = "cusVat")
    private Customer customer;

    @OneToOne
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