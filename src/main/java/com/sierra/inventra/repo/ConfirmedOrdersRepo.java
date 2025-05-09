package com.sierra.inventra.repo;

import com.sierra.inventra.model.ConfirmedOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface ConfirmedOrdersRepo extends JpaRepository<ConfirmedOrders, Integer> {
}