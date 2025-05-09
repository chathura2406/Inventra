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
    private int poNumber;
    private int soNumber;
    private Type type;
    private String rejectedby;
    private String reason;

    public enum Type {
        PURCHASE,
        SELL
    }
}