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
public class SellOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "so_number")
    private int soNumber;

    @OneToOne
    @JoinColumn(name = "cusVat", referencedColumnName = "cusVat")
    private Customer customer;

    @OneToOne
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
