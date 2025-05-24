package com.sierra.inventra.repo;


import com.sierra.inventra.model.SellOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SellOrderRepo extends JpaRepository<SellOrders, Integer> {

//    PurchaseOrders findByStatus(String status);

    // Custom method to find orders by status
    List<SellOrders> findByStatus(String status);

}
