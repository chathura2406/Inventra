package com.sierra.inventra.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class RejectedOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int rejectid;

    @OneToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "po_number", referencedColumnName = "po_number")
    private PurchaseOrders purchaseOrder;

    @OneToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "so_number", referencedColumnName = "so_number")
    private SellOrders sellOrder;

    @Enumerated(EnumType.STRING)
    private Type type;

    private String rejectedby;
    private String reason;

    public enum Type {
        PURCHASE,
        SELL
    }
}