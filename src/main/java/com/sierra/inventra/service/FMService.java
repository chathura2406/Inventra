package com.sierra.inventra.service;


import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.StockDto;
import com.sierra.inventra.dto.TransactionsDto;
import com.sierra.inventra.model.*;
import com.sierra.inventra.repo.*;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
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
    private SellOrderRepo sellOrderRepo;

    @Autowired
    private TransactionRepo transactionRepo;

    @Autowired
    private RejectRepo rejectRepo;




    public List<PurchaseOrderDto> getConfirmOrders() {


        List<PurchaseOrders> approvedPurchaseOrders = purchaseOrderRepo.findByStatus("CONFIRMED");                //get all orders from the ConfirmOrder table
        List<SellOrders> approvedSellOrders = sellOrderRepo.findByStatus("CONFIRMED");

        List<PurchaseOrderDto> result = new ArrayList<>();                                 //Create dto instance to save merged data from both Orders and ConfirmOrders table

        for (PurchaseOrders pConfirm : approvedPurchaseOrders) {                                     //Looping through every order in the confirmOrders List

            PurchaseOrderDto pDto = new PurchaseOrderDto();

            // Map simple fields from PurchaseOrders
            pDto.setPoNumber(pConfirm.getPoNumber());
            pDto.setQuantity(pConfirm.getQuantity());
            pDto.setRate(pConfirm.getRate());
            pDto.setTotalAmount(pConfirm.getTotalAmount());
            pDto.setDate(pConfirm.getDate());
            pDto.setStatus(pConfirm.getStatus());
            pDto.setType("P");

            // Map fields from a related Supplier
            Supplier supplier = pConfirm.getSupplier();
            if (supplier != null) {
                pDto.setSupVat(supplier.getSupVat());
                pDto.setSupName(supplier.getSupName());
                pDto.setSupAddress(supplier.getSupAddress());
                pDto.setSupEmail(supplier.getSupEmail());
                pDto.setSupAccountNumber(supplier.getSupAccountNumber());
                pDto.setSupAccountBranch(supplier.getSupAccountBranch());
            }

            // Map stock fields
            Stocks stock = pConfirm.getItemCode();
            if (stock != null) {
                StockDto stockDto = new StockDto();
                stockDto.setItemCode(stock.getItemCode());
                stockDto.setItemName(stock.getItemName());

                pDto.setItemCode(stockDto); // Assuming setItemCode expects a StockDto
            }


            result.add(pDto);
        }


        for (SellOrders sConfirm : approvedSellOrders) {                                     //Looping through every order in the confirmOrders List

            PurchaseOrderDto sDto = new PurchaseOrderDto();

            // Map simple fields from SellOrders
            sDto.setSoNumber(sConfirm.getSoNumber());
            sDto.setQuantity(sConfirm.getQuantity());
            sDto.setRate(sConfirm.getRate());
            sDto.setTotalAmount(sConfirm.getTotalAmount());
            sDto.setDate(sConfirm.getDate());
            sDto.setStatus(sConfirm.getStatus());
            sDto.setType("S");

            // Map fields from a related Customer
            Customer customer = sConfirm.getCustomer();
            if (customer != null) {
                sDto.setCusVat(customer.getCusVat());
                sDto.setCusName(customer.getCusName());
                sDto.setCusAddress(customer.getCusAddress());
                sDto.setCusEmail(customer.getCusEmail());
                sDto.setCusAccountNumber(customer.getCusAccountNumber());
                sDto.setCusAccountBranch(customer.getCusAccountBranch());
            }

            // Map stock fields
            Stocks stock = sConfirm.getItemCode();
            if (stock != null) {
                StockDto stockDto = new StockDto();
                stockDto.setItemCode(stock.getItemCode());
                stockDto.setItemName(stock.getItemName());

                sDto.setItemCode(stockDto); // Assuming setItemCode expects a StockDto
            }




            result.add(sDto);


        }

        result.sort(Comparator.comparing(PurchaseOrderDto::getDate));

        return result;
    }

    public List<TransactionsDto> getTransactions() {
        List<Transactions> transactions = transactionRepo.findAll();
        List<TransactionsDto> result = new ArrayList<>();

        for (Transactions tx : transactions) {
            TransactionsDto txdto = modelMapper.map(tx, TransactionsDto.class);

            if (tx.getPurchaseOrder() != null) {
                PurchaseOrders order = tx.getPurchaseOrder();
                txdto.setType("P");
                txdto.setSupName(order.getSupplier().getSupName());
                txdto.setItemName(order.getItemCode().getItemName());
                txdto.setTotalAmount(order.getTotalAmount());
                txdto.setQuantity(order.getQuantity());
                txdto.setPoNumber(order.getPoNumber());

            } else if (tx.getSellOrder() != null) {
                SellOrders order = tx.getSellOrder();
                txdto.setType("S");
                txdto.setCusName(order.getCustomer().getCusName()); // using supName field for now
                txdto.setItemName(order.getItemCode().getItemName());
                txdto.setTotalAmount(order.getTotalAmount());
                txdto.setQuantity(order.getQuantity());
                txdto.setSoNumber(order.getSoNumber()); // reuse poNumber field
            }

            result.add(txdto);
        }

        return result;
    }




    @Transactional
    public String settleOrder(int poNumber, int txId, LocalDate date) {
        try {
            // Find the order by poNumber
            List<ConfirmOrders> confirmOrders = confirmOrdersRepo.findByPurchaseOrder_PoNumber(poNumber);

            if (confirmOrders.isEmpty()) {
                confirmOrders = confirmOrdersRepo.findBySellOrder_SoNumber(poNumber);

                if (confirmOrders.isEmpty()) {
                    return "Order " + poNumber + " not found";
                }
            }


            ConfirmOrders confirmOrder = confirmOrders.get(0);
            ConfirmOrders.orderType type = confirmOrder.getType();
            if (type == ConfirmOrders.orderType.P) {
                PurchaseOrders order = confirmOrder.getPurchaseOrder();
                if (order == null) {
                    return "PurchaseOrder not linked to ConfirmOrder";
                }

                order.setStatus("SETTLED");
                purchaseOrderRepo.save(order);

                Transactions transaction = new Transactions();
                transaction.setTxId(txId);
                transaction.setDate(date);
                transaction.setPurchaseOrder(order);
                transaction.setType(Transactions.orderType.P);

                transactionRepo.save(transaction);

                return "Purchase Order " + poNumber + " has been SETTLED.";

            } else if (type == ConfirmOrders.orderType.S) {
                SellOrders order = confirmOrder.getSellOrder();
                if (order == null) {
                    return "SellOrder not linked to ConfirmOrder";
                }

                order.setStatus("SETTLED");
                sellOrderRepo.save(order);

                Transactions transaction = new Transactions();
                transaction.setTxId(txId);
                transaction.setDate(date);
                transaction.setSellOrder(order);
                transaction.setType(Transactions.orderType.S);
                transactionRepo.save(transaction);


                return "Sales Order " + poNumber + " has been SETTLED.";

            } else {
                return "Unknown order type for order " + poNumber;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to settle order: " + e.getMessage();
        }
    }


    @Transactional
    public String rejectOrder(int poNumber, LocalDate date) {
        try {
            // Find the order by poNumber (could be PO or SO)
            List<ConfirmOrders> confirmOrders = confirmOrdersRepo.findByPurchaseOrder_PoNumber(poNumber);
            if (confirmOrders.isEmpty()) {
                confirmOrders = confirmOrdersRepo.findBySellOrder_SoNumber(poNumber);

                if (confirmOrders.isEmpty()) {
                    return "Order " + poNumber + " not found";
                }
            }

            // Get the relevant ConfirmOrder
            ConfirmOrders confirmOrder = confirmOrders.get(0);
            ConfirmOrders.orderType type = confirmOrder.getType();

            if (type == ConfirmOrders.orderType.P) {
                PurchaseOrders order = confirmOrder.getPurchaseOrder();
                if (order == null) {
                    return "PurchaseOrder not linked to ConfirmOrder";
                }

                order.setStatus("REJECTED");
                purchaseOrderRepo.save(order);

                RejectOrders rejectOrder = new RejectOrders();
                rejectOrder.setRejectedBy("FM");
                rejectOrder.setPurchaseOrder(order);
                rejectOrder.setDate(date);
                rejectOrder.setOrderType(RejectOrders.orderType.P);

                rejectRepo.save(rejectOrder);

                return "Purchase Order " + poNumber + " has been REJECTED.";
            } else if (type == ConfirmOrders.orderType.S) {
                SellOrders order = confirmOrder.getSellOrder();
                if (order == null) {
                    return "SellOrder not linked to ConfirmOrder";
                }

                order.setStatus("REJECTED");
                sellOrderRepo.save(order);

                RejectOrders rejectOrder = new RejectOrders();
                rejectOrder.setRejectedBy("FM");
                rejectOrder.setSellOrder(order);
                rejectOrder.setDate(date);
                rejectOrder.setOrderType(RejectOrders.orderType.S);

                rejectRepo.save(rejectOrder);

                return "Sales Order " + poNumber + " has been REJECTED.";
            } else {
                return "Unknown order type for order " + poNumber;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to reject order: " + e.getMessage();
        }
    }








}