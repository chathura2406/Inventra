package com.sierra.inventra.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class OrderDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrementing primary key
    private int decisionId;

    private int poNumber;  // Order number associated with the decision
    private String decision; // "VALIDATED" or "NEEDS_RESTOCK"
    private String reason; // Explanation for the decision (optional)


}