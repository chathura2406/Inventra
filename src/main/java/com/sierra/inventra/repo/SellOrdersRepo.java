package com.sierra.inventra.repo;

import com.sierra.inventra.model.SellOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SellOrdersRepo extends JpaRepository<SellOrders, Integer> {
    List<SellOrders> findByStatus(String status);
}