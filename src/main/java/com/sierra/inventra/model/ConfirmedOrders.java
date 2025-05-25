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
public class ConfirmedOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int confirmedid;

    @OneToOne
    @JoinColumn(name = "po_number", referencedColumnName = "po_number")
    private PurchaseOrders purchaseOrder;

    @OneToOne
    @JoinColumn(name = "so_number", referencedColumnName = "so_number")
    private SellOrders sellorder;

    private Date date;
    private int discount;

    @Enumerated(EnumType.STRING)
    private Type type;

    public enum Type {
        PURCHASE,
        SELL
    }
}