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
    private int poNumber;
    private int soNumber;
    private Date date;
    private int discount;
    private Type type;

    public enum Type {
        PURCHASE,
        SELL
    }
}