package com.sierra.inventra.repo;

import com.sierra.inventra.model.PurchaseOrders;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepo extends JpaRepository<PurchaseOrders, Integer> {

//    PurchaseOrders findByStatus(String status);

    // Custom method to find orders by status
    List<PurchaseOrders> findByStatus(String status);

    PurchaseOrders findByPoNumber(int poNumber);

    @Modifying
    @Transactional
    @Query("DELETE FROM PurchaseOrders o WHERE o.poNumber = :poNumber AND LOWER(o.status) = 'pending'")
    int deleteIfPending(@Param("poNumber") Integer poNumber);
}

