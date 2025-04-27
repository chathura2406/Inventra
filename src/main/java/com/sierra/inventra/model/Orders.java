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

public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-incrementing strategy
    private int poNumber;

    @Column(name = "sup_name")
    private String supName;

    private String supAddress;
    private int supVAT;
    private int itemCode;
    private String itemName;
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