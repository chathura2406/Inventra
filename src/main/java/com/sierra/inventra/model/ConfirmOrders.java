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
public class ConfirmOrders {


    public enum orderType {
        P, S
    }



    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // auto-incrementing strategy
    private int confirmedId;


    @OneToOne
    @JoinColumn(name = "poNumber", referencedColumnName = "poNumber")
    private PurchaseOrders purchaseOrder;

    @OneToOne
    @JoinColumn(name = "soNumber", referencedColumnName = "soNumber")
    private SellOrders sellOrder;

    private int discount;
    @Enumerated(EnumType.STRING)
    private orderType type;
    private LocalDate date;

}
