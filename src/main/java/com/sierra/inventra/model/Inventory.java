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
public class Inventory {


    public enum orderType {
        P, S
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-incrementing strategy
    private int inventoryId;

    @OneToOne
    @JoinColumn(name = "poNumber", referencedColumnName = "poNumber")
    private PurchaseOrders purchaseOrder;

    @ManyToOne
    @JoinColumn(name = "itemCode", referencedColumnName = "itemCode")
    private PurchaseOrders itemCode;

    private int soNumber;

    @Enumerated(EnumType.STRING)
    private orderType type;
    private LocalDate date;
}
