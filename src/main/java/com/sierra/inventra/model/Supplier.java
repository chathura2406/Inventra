package com.sierra.inventra.model;


import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data

public class Supplier {

    @Id
    private int supVat;

    private String supName;
    private String supAddress;
    private String supEmail;
    private String supAccountNumber;
    private String supAccountBranch;

    // One supplier can have many orders
    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL)
    private List<PurchaseOrders> orders;



}
