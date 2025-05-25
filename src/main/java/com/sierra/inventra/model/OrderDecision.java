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
public class OrderDecision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int decisionId;

    @OneToOne
    @JoinColumn(name = "poNumber", referencedColumnName = "poNumber")
    private PurchaseOrders purchaseOrder;

    @OneToOne
    @JoinColumn(name = "soNumber", referencedColumnName = "soNumber")
    private SellOrders sellOrder;

    @Enumerated(EnumType.STRING)
    private orderType orderType;

    private String decision;
    private Date date;

    public enum orderType {
        P,
        S
    }
}