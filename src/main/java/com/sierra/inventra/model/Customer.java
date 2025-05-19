package com.sierra.inventra.model;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data

public class Customer {

    @Id
    private int cusVat;

    private String cusName;
    private String cusAddress;
    private String cusEmail;
    private String cusAccountNumber;
    private String cusAccountBranch;
}
