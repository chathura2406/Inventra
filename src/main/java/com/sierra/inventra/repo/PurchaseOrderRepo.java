package com.sierra.inventra.repo;

import com.sierra.inventra.model.PurchaseOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepo extends JpaRepository<PurchaseOrders, Integer> {

//    PurchaseOrders findByStatus(String status);

    // Custom method to find orders by status
    List<PurchaseOrders> findByStatus(String status);

}
