package com.sierra.inventra.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Stocks {
    @Id
    @Column(name = "item_code")
    private int itemCode;
    private String itemName;
    private int maxStock;
    private int inStock;

}