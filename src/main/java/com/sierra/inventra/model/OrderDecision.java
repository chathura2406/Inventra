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
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrementing primary key
    private int decisionId;

    private int poNumber;
    private int soNumber;
    private Type type;
    private String decision; // "VALIDATED" or "NEEDS_RESTOCK"
    private Date date;

    public enum Type {
        PURCHASE,
        SELL
    }
}