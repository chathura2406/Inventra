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

public class RejectOrders {

    public enum orderType {
        P, S
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-incrementing strategy
    private int rejectId;

    @OneToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "poNumber", referencedColumnName = "poNumber")
    private PurchaseOrders purchaseOrder;

    private int soNumber;
    private String rejectedBy;
    private String reason;

    @Enumerated(EnumType.STRING)
    private orderType type;

    private LocalDate date;


}