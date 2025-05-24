package com.sierra.inventra.repo;


import com.sierra.inventra.model.Transactions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface TransactionRepo extends JpaRepository<Transactions, Integer> {


    List<Transactions> findByPurchaseOrder_PoNumber(Integer poNumber);
    List<Transactions> findBySellOrder_SoNumber(Integer soNumber);

}