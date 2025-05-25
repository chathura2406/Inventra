package com.inventra.inventorymanagement.repository;

import com.inventra.inventorymanagement.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
