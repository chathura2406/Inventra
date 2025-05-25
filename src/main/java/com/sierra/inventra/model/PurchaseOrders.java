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
public class PurchaseOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "po_number")
    private int poNumber;

    @ManyToOne
    @JoinColumn(name = "supVat", referencedColumnName = "supVat")
    private Supplier supplier;

    @ManyToOne
    @JoinColumn(name = "item_code", referencedColumnName = "item_code")
    private Stocks itemCode;

    private int quantity;
    private int rate;
    private int totalAmount;
    private Date date;
    private String status;

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = "PENDING";
        }
    }
}
