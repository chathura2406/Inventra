package com.sierra.inventra.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Customer {
    @Id
    private int customerVat;
    // Correct getter for name (matches field type)
    @Getter
    private String customerName;
    // Correct getter for address (matches field type)
    @Getter
    private String customerAddress;
    private String customerEmail;

    private String cusAccountNumber;
    private String cusAccountBranch;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SellOrders> sellOrders;

}