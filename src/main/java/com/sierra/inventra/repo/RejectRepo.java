package com.sierra.inventra.repo;

import com.sierra.inventra.model.ConfirmOrders;
import com.sierra.inventra.model.RejectOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface RejectRepo extends JpaRepository<RejectOrders, Integer> {
    List<RejectOrders> findByPurchaseOrder_PoNumber(Integer poNumber);
    List<RejectOrders> findBySellOrder_SoNumber(Integer soNumber);
}