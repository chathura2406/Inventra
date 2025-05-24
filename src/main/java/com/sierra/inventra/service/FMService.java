package com.sierra.inventra.service;

import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.TransactionsDto;
import com.sierra.inventra.model.PurchaseOrders;
import com.sierra.inventra.model.RejectOrders;
import com.sierra.inventra.model.Transactions;
import com.sierra.inventra.repo.PurchaseOrderRepo;
import com.sierra.inventra.repo.RejectRepo;
import com.sierra.inventra.repo.TransactionRepo;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;


@Service
@Transactional
public class FMService {
    @Autowired
    private PurchaseOrderRepo purchaseOrderRepo;

    @Autowired
    private RejectRepo rejectRepo;

    @Autowired
    private TransactionRepo transactionRepo;

    @Autowired
    private ModelMapper modelMapper;

    public List<PurchaseOrderDto> getConfirmedOrders() {
        List<PurchaseOrders> approvedOrders = purchaseOrderRepo.findByStatus("CONFIRMED");
        return modelMapper.map(approvedOrders, new TypeToken<List<PurchaseOrderDto>>() {
        }.getType());
    }

    @Transactional
    public String settleOrder(int poNumber, int txId) {
        Optional<PurchaseOrders> optionalOrder = purchaseOrderRepo.findById(poNumber);
        if (optionalOrder.isPresent()) {
            PurchaseOrders order = optionalOrder.get();
            order.setStatus("SETTLED"); // Set status to "CONFIRMED"
            purchaseOrderRepo.save(order); // Save the updated order

            //MAP the orders to transactions and set additional fields
            Transactions transaction = modelMapper.map(order, Transactions.class);

            transaction.setTxId(txId);             // Set the txID

            transactionRepo.save(transaction);

            return "Order " + poNumber + " has been SETTLED.";
        } else {
            return "Order not found!";
        }

    }

    public String rejectOrder(int poNumber) {
        //Add order details to rejectOrders
        PurchaseOrders order = purchaseOrderRepo.findById(poNumber).get();

        // Map the order to RejectOrders and set additional fields
        RejectOrders rejectOrder = modelMapper.map(order, RejectOrders.class);

        rejectOrder.setRejectedBy("FM");   // Set the person rejecting the order
//        rejectOrder.setReason(rejectionReason);  // Set the reason for rejection


        //add data to the reject order table
        rejectRepo.save(rejectOrder);
        //Delete Order from the database

        purchaseOrderRepo.delete(order);

        // Return a success message
        return "Order " + poNumber + " has been REJECTED.";
    }


    public List<TransactionsDto> getTransactions() {

        List<Transactions> settledOrders = transactionRepo.findAll();  //retrieve all the transaction data
        return modelMapper.map(settledOrders, new TypeToken<List<TransactionsDto>>() {
        }.getType());
    }


}
