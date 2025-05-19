package com.sierra.inventra.service;


import com.sierra.inventra.dto.ConfirmOrdersDto;
import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.TransactionsDto;
import com.sierra.inventra.model.*;
import com.sierra.inventra.repo.ConfirmOrdersRepo;
import com.sierra.inventra.repo.PurchaseOrderRepo;
import com.sierra.inventra.repo.RejectRepo;
import com.sierra.inventra.repo.TransactionRepo;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class FMService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ConfirmOrdersRepo confirmOrdersRepo;

    @Autowired
    private PurchaseOrderRepo purchaseOrderRepo;

    @Autowired
    private TransactionRepo transactionRepo;

    @Autowired
    private RejectRepo rejectRepo;




    public List<PurchaseOrderDto> getConfirmOrders() {


        List<PurchaseOrders> approvedOrders = purchaseOrderRepo.findByStatus("CONFIRMED");                //get all orders from the ConfirmOrder table
        List<PurchaseOrderDto> result = new ArrayList<>();                                 //Create dto instance to save merged data from both Orders and ConfirmOrders table

        for (PurchaseOrders confirm : approvedOrders) {                                     //Looping through every order in the confirmOrders List

            PurchaseOrderDto dto = new PurchaseOrderDto();

            // Map simple fields from PurchaseOrders
            dto.setPoNumber(confirm.getPoNumber());
            dto.setQuantity(confirm.getQuantity());
            dto.setRate(confirm.getRate());
            dto.setTotalAmount(confirm.getTotalAmount());
            dto.setDate(confirm.getDate());
            dto.setStatus(confirm.getStatus());

            // Map fields from related Supplier
            Supplier supplier = confirm.getSupplier();
            if (supplier != null) {
                dto.setSupVAT(supplier.getSupVat());
                dto.setSupName(supplier.getSupName());
                dto.setSupAddress(supplier.getSupAddress());
                dto.setSupEmail(supplier.getSupEmail());
                dto.setSupAccountNumber(supplier.getSupAccountNumber());
                dto.setSupAccountBranch(supplier.getSupAccountBranch());
            }



            result.add(dto);
        }

        return result;
    }

    public List<TransactionsDto> getTransactions() {
        List<Transactions> transactions = transactionRepo.findAll();                   //get all orders from the ConfirmOrder table
        List<TransactionsDto> result = new ArrayList<>();                                 //Create dto instance to save merged data from both PurchaseOrders and ConfirmOrders table

        for (Transactions tx : transactions) {                                     //Looping through every order in the confirmOrders List
            TransactionsDto txdto = modelMapper.map(tx, TransactionsDto.class);

            // Fetch related order details using a foreign key
            PurchaseOrders order = tx.getPurchaseOrder();
            Supplier supplier = order.getSupplier();
            Stocks stocks = order.getItemCode();

            txdto.setSupName(supplier.getSupName());
            txdto.setItemName(stocks.getItemName());
            txdto.setTotalAmount(order.getTotalAmount());
            txdto.setQuantity(order.getQuantity());
            txdto.setPoNumber(order.getPoNumber());

            result.add(txdto);
        }

        return result;
    }


    @Transactional
    public String settleOrder(int poNumber, int txId, LocalDate date) {
        try {
            //find the order by poNumber
            List<ConfirmOrders> confirmOrders = confirmOrdersRepo.findByPurchaseOrder_PoNumber(poNumber);
            if (confirmOrders.isEmpty()) {
                return "Order " + poNumber + " not found";
            }

            ConfirmOrders confirmOrder = confirmOrders.get(0);
            PurchaseOrders order = confirmOrder.getPurchaseOrder();
            if (order == null) {
                return "PurchaseOrder not linked to ConfirmOrder";
            }

            //Update the status of the Order table as SETTLED
            order.setStatus("SETTLED");
            purchaseOrderRepo.save(order);

            //Map the orders to transaction table
            Transactions transaction = new Transactions();
            transaction.setTxId(txId);
            transaction.setDate(date);


            transaction.setPurchaseOrder(order);

            transactionRepo.save(transaction);


            return "Order " + poNumber + " has been SETTLED.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to settle order: " + e.getMessage();
        }
    }

    @Transactional
    public String rejectOrder(int poNumber, LocalDate date){

        try {
            //find the order by poNumber
            List<ConfirmOrders> confirmOrders = confirmOrdersRepo.findByPurchaseOrder_PoNumber(poNumber);
            if (confirmOrders.isEmpty()) {
                return "Order " + poNumber + " not found";
            }

            //get the relevant details from the order table
            ConfirmOrders confirmOrder = confirmOrders.get(0);
            PurchaseOrders order = confirmOrder.getPurchaseOrder();
            if (order == null) {
                return "PurchaseOrder not linked to ConfirmOrder";
            }


            //Update the status of the Order table as REJECTED
            order.setStatus("REJECTED");
            purchaseOrderRepo.save(order);


            // Map the order to RejectOrders and set additional fields
            RejectOrders rejectOrder = new RejectOrders();

            rejectOrder.setRejectedBy("FM");   //Set the person rejecting the order

            rejectOrder.setPurchaseOrder(order);
            rejectOrder.setDate(date);
            rejectRepo.save(rejectOrder);





            return "Order " + poNumber + " has been REJECTED.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to settle order: " + e.getMessage();
        }



    }


}