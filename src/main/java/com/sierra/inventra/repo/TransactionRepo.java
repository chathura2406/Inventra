package com.sierra.inventra.repo;

import com.sierra.inventra.model.Transactions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface TransactionRepo extends JpaRepository<Transactions, Integer> {
}