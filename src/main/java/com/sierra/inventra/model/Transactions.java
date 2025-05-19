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
public class Transactions {

    public enum orderType {
        P, S
    }

    @Id
    private int txId;

    @OneToOne
    @JoinColumn(name = "poNumber", referencedColumnName = "poNumber")
    private PurchaseOrders purchaseOrder;


    private int soNumber;

    @Enumerated(EnumType.STRING)
    private orderType type;

    private LocalDate date;

}