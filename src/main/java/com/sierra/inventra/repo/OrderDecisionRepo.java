package com.sierra.inventra.repo;

import com.sierra.inventra.model.OrderDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OrderDecisionRepo extends JpaRepository<OrderDecision, Integer> {
    Optional<OrderDecision> findByPoNumber(int poNumber);
    Optional<OrderDecision> findBySoNumber(int soNumber);
}