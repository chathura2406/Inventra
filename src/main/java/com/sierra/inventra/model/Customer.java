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
    private int cusVat;
    // Correct getter for name (matches field type)
    @Getter
    private String cusName;
    // Correct getter for address (matches a field type)
    @Getter
    private String cusAddress;
    private String cusEmail;

    private String cusAccountNumber;
    private String cusAccountBranch;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SellOrders> sellOrders;

}