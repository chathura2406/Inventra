package com.sierra.inventra.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Transactions {
    @Id
    private int txId;
    private int poNumber;
    private String supName;
    private String itemName;
    private int quantity;
    private int rate;
    private int totalAmount;
    private LocalDate date;

}