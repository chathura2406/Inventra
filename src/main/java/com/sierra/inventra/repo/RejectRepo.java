package com.sierra.inventra.repo;

import com.sierra.inventra.model.RejectOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface RejectRepo extends JpaRepository<RejectOrders, Integer> {
}
