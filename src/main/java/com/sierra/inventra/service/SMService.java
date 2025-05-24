package com.sierra.inventra.service;


import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.model.PurchaseOrders;
import com.sierra.inventra.repo.PurchaseOrderRepo;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SMService {

    @Autowired
    private PurchaseOrderRepo purchaseOrderRepo;

    @Autowired
    private ModelMapper modelMapper;

    public List<PurchaseOrderDto> getPendingOrders() {
        List<PurchaseOrders> pendingOrders = purchaseOrderRepo.findByStatus("PENDING");
        return modelMapper.map(pendingOrders, new TypeToken<List<PurchaseOrderDto>>() {
        }.getType());
    }

    @Transactional
    public String acceptOrder(int poNumber) {
        Optional<PurchaseOrders> optionalOrder = purchaseOrderRepo.findById(poNumber);
        if (optionalOrder.isPresent()) {
            PurchaseOrders order = optionalOrder.get();
            order.setStatus("APPROVED"); // Set status to "APPROVED"
            purchaseOrderRepo.save(order); // Save the updated order
            return "Order " + poNumber + " has been approved.";
        } else {
            return "Order not found!";
        }

    }

    public String rejectOrder(int poNumber) {
//        Optional<PurchaseOrders> optionalOrder = orderRepo.findById(poNumber);
//        if (optionalOrder.isPresent()) {
            PurchaseOrders order = purchaseOrderRepo.findById(poNumber).get();
            order.setStatus("REJECTED"); // Set status to "APPROVED"
            purchaseOrderRepo.save(order); // Save the updated order
            return "Order " + poNumber + " has been rejected.";
//        } else {
//            return "Order not found!";
//        }

    }
    }
