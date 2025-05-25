package com.sierra.inventra.service;

import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.SellOrdersDto;
import com.sierra.inventra.dto.StockDto;
import com.sierra.inventra.model.*;
import com.sierra.inventra.repo.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class COOService {

    @Autowired
    private RejectRepo rejectRepo;

    @Autowired
    private PurchaseOrderRepo purchaseOrderRepo;

    @Autowired
    private SellOrderRepo sellOrderRepo;

    @Autowired
    private ConfirmOrdersRepo confirmOrdersRepo;

    @Autowired
    private OrderDecisionRepo orderDecisionRepo;

    public List<Object> getValidatedOrders() {
        // Get validated orders from both tables
        List<PurchaseOrders> validatedPurchaseOrders = purchaseOrderRepo.findByStatus("VALIDATED");
        List<SellOrders> validatedSellOrders = sellOrderRepo.findByStatus("VALIDATED");

        List<Object> allValidatedOrders = new ArrayList<>();

        // Map purchase orders to DTOs with nested objects
        List<PurchaseOrderDto> purchaseDtos = validatedPurchaseOrders.stream().map(order -> {
            PurchaseOrderDto dto = new PurchaseOrderDto();
            dto.setPoNumber(order.getPoNumber());
            dto.setStatus(order.getStatus());
            dto.setQuantity(order.getQuantity());
            dto.setRate(order.getRate());
            dto.setTotalAmount(order.getTotalAmount());
            dto.setDate(order.getDate());

            // Map supplier fields
            if (order.getSupplier() != null) {
                dto.setSupVat(order.getSupplier().getSupVat());
                dto.setSupName(order.getSupplier().getSupName());
                dto.setSupAddress(order.getSupplier().getSupAddress());
                dto.setSupEmail(order.getSupplier().getSupEmail());
                dto.setSupAccountNumber(order.getSupplier().getSupAccountNumber());
                dto.setSupAccountBranch(order.getSupplier().getSupAccountBranch());
            }

            // Map stock fields using StockDto
            if (order.getItemCode() != null) {
                Stocks stocks = order.getItemCode();
                StockDto stockDto = new StockDto();
                stockDto.setItemCode(stocks.getItemCode());
                stockDto.setItemName(stocks.getItemName());
                stockDto.setMaxStock(stocks.getMaxStock());
                stockDto.setInStock(stocks.getInStock());

                dto.setItemCode(stockDto);
            }

            return dto;
        }).collect(Collectors.toList());
        allValidatedOrders.addAll(purchaseDtos);

        // Map sell orders to DTOs with nested objects
        List<SellOrdersDto> sellDtos = validatedSellOrders.stream().map(order -> {
            SellOrdersDto dto = new SellOrdersDto();
            dto.setSoNumber(order.getSoNumber());
            dto.setStatus(order.getStatus());
            dto.setQuantity(order.getQuantity());
            dto.setRate(order.getRate());
            dto.setTotalAmount(order.getTotalAmount());
            dto.setDate(order.getDate());

            // Map customer fields
            if (order.getCustomer() != null) {
                dto.setCusVat(order.getCustomer().getCusVat());
                dto.setCusName(order.getCustomer().getCusName());
                dto.setCusAddress(order.getCustomer().getCusAddress());
                dto.setCusEmail(order.getCustomer().getCusEmail());
                dto.setCusAccountNumber(order.getCustomer().getCusAccountNumber());
                dto.setCusAccountBranch(order.getCustomer().getCusAccountBranch());
            }

            // Map stock fields using StockDto
            if (order.getItemCode() != null) {
                Stocks stocks = order.getItemCode();
                StockDto stockDto = new StockDto();
                stockDto.setItemCode(stocks.getItemCode());
                stockDto.setItemName(stocks.getItemName());
                stockDto.setMaxStock(stocks.getMaxStock());
                stockDto.setInStock(stocks.getInStock());

                dto.setItemCode(stockDto);
            }

            return dto;
        }).collect(Collectors.toList());
        allValidatedOrders.addAll(sellDtos);

        return allValidatedOrders;
    }

    @Transactional
    public String confirmOrder(int orderNumber) {
        // First check if it's a purchase order
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrderRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            order.setStatus("CONFIRMED");
            purchaseOrderRepo.save(order);

            // Save to confirmed orders table
            ConfirmOrders confirmed = new ConfirmOrders();
            confirmed.setPurchaseOrder(order);
            confirmed.setDate(LocalDate.now());
            confirmed.setType(ConfirmOrders.orderType.P);
            confirmOrdersRepo.save(confirmed);

            return "Purchase Order " + orderNumber + " has been CONFIRMED.";
        }

        // If not a purchase order, check if it's a sell order
        Optional<SellOrders> optionalSellOrder = sellOrderRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            order.setStatus("CONFIRMED");
            sellOrderRepo.save(order);

            // Save to confirmed orders table
            ConfirmOrders confirmed = new ConfirmOrders();
            confirmed.setSellOrder(order);
            confirmed.setDate(LocalDate.now());

            confirmed.setType(ConfirmOrders.orderType.S);
            confirmOrdersRepo.save(confirmed);

            return "Sell Order " + orderNumber + " has been CONFIRMED.";
        }

        return "Order not found!";
    }

    public String rejectOrder(int orderNumber) {
        // First check if it's a purchase order
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrderRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            order.setStatus("REJECTED");
            purchaseOrderRepo.save(order);

            // Save to rejected orders table
            RejectOrders rejected = new RejectOrders();
            rejected.setPurchaseOrder(order);
            rejected.setRejectedBy("COO");
            rejected.setReason("Rejected by COO");
            rejected.setOrderType(RejectOrders.orderType.P);
            rejectRepo.save(rejected);

            return "Purchase Order " + orderNumber + " has been rejected.";
        }

        // If not a purchase order, check if it's a sell order
        Optional<SellOrders> optionalSellOrder = sellOrderRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            order.setStatus("REJECTED");
            sellOrderRepo.save(order);

            // Save to rejected orders table
            RejectOrders rejected = new RejectOrders();
            rejected.setSellOrder(order);
            rejected.setRejectedBy("COO");
            rejected.setReason("Rejected by COO");
            rejected.setOrderType(RejectOrders.orderType.S);
            rejectRepo.save(rejected);

            return "Sell Order " + orderNumber + " has been rejected.";
        }

        return "Order not found!";
    }

    public String getOrderDecision(int orderNumber) {
        // First check if it's a purchase order
        Optional<OrderDecision> purchaseDecision = orderDecisionRepo.findByPurchaseOrder_PoNumber(orderNumber);
        if (purchaseDecision.isPresent()) {
            return purchaseDecision.get().getDecision();
        }

        // If not a purchase order, check if it's a sell order
        Optional<OrderDecision> sellDecision = orderDecisionRepo.findBySellOrder_SoNumber(orderNumber);
        if (sellDecision.isPresent()) {
            return sellDecision.get().getDecision();
        }

        return "No decision available";
    }
}
