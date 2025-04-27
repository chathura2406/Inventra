package com.sierra.inventra.model;

import jakarta.persistence.*;
import jdk.jfr.Timestamp;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Orders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int poNumber;

    @Column(name = "sup_name")
    private String supName;
    private String supAddress;
    private int supVAT;
    private String itemCode;

    @Column(name = "item_name")
    private String itemName;
    private int quantity;
    private int rate;
    private int totalAmount;

    @CreationTimestamp
    @Column(name = "order_date")
    private LocalDate orderDate;

    private String status;

    @PrePersist
    public void prePersist() {
        if (orderDate == null) {
            orderDate = LocalDate.now();
        }
        if (status == null) {
            status = "PENDING";
        }
    }
}