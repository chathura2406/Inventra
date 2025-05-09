package com.sierra.inventra.repo;

import com.sierra.inventra.model.RejectedOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface RejectedRepo extends JpaRepository<RejectedOrders, Integer> {
}