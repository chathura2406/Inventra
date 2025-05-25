package com.sierra.inventra.repo;


import com.sierra.inventra.model.ConfirmOrders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConfirmOrdersRepo extends JpaRepository<ConfirmOrders, Integer> {

    List<ConfirmOrders> findByPurchaseOrder_PoNumber(Integer poNumber);
    List<ConfirmOrders> findBySellOrder_SoNumber(Integer soNumber);


}