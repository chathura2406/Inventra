package com.sierra.inventra.repo;


import com.sierra.inventra.model.Supplier;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierRepo extends JpaRepository<Supplier, Integer> {
    // Add custom queries if needed
}
