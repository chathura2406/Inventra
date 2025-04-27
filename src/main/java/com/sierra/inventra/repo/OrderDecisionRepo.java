package com.sierra.inventra.repo;

import com.sierra.inventra.model.OrderDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderDecisionRepo extends JpaRepository<OrderDecision, Integer> {
}