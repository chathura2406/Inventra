package com.sierra.inventra.repo;

import com.sierra.inventra.model.PurchaseOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PurchaseOrdersRepo extends JpaRepository<PurchaseOrders, Integer> {
    List<PurchaseOrders> findByStatus(String status);
}