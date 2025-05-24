package com.sierra.inventra.service;


import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.model.PurchaseOrders;
import com.sierra.inventra.model.RejectOrders;
import com.sierra.inventra.repo.PurchaseOrderRepo;
import com.sierra.inventra.repo.RejectRepo;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class COOService {

    @Autowired
    private PurchaseOrderRepo purchaseOrderRepo;

    @Autowired
    private RejectRepo rejectRepo;

    @Autowired
    private ModelMapper modelMapper;

    public List<PurchaseOrderDto> getApprovedOrders() {
        List<PurchaseOrders> approvedOrders = purchaseOrderRepo.findByStatus("APPROVED");
        return modelMapper.map(approvedOrders, new TypeToken<List<PurchaseOrderDto>>() {
        }.getType());
    }

    @Transactional
    public String confirmOrder(int poNumber) {
        Optional<PurchaseOrders> optionalOrder = purchaseOrderRepo.findById(poNumber);
        if (optionalOrder.isPresent()) {
            PurchaseOrders order = optionalOrder.get();
            order.setStatus("CONFIRMED"); // Set status to "CONFIRMED"
            purchaseOrderRepo.save(order); // Save the updated order
            return "Order " + poNumber + " has been CONFIRMED.";
        } else {
            return "Order not found!";
        }

    }

    public String rejectOrder(int poNumber) {
        //Add order details to rejectOrders
        PurchaseOrders order = purchaseOrderRepo.findById(poNumber).get();

        // Map the order to RejectOrders and set additional fields
        RejectOrders rejectOrder = modelMapper.map(order, RejectOrders.class);

        rejectOrder.setRejectedBy("COO");   // Set the person rejecting the order
//        rejectOrder.setReason(rejectionReason);  // Set the reason for rejection


        //add data to the reject order table
        rejectRepo.save(rejectOrder);
        //Delete Order from the database

        purchaseOrderRepo.delete(order);

        // Return a success message
        return "Order " + poNumber + " has been REJECTED.";
    }
}
