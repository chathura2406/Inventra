package com.sierra.inventra.service;

import com.sierra.inventra.dto.PurchaseOrderDto;
import com.sierra.inventra.dto.SellOrdersDto;
import com.sierra.inventra.dto.RejectOrdersDto;
import com.sierra.inventra.dto.StockDto;
import com.sierra.inventra.model.*;
import com.sierra.inventra.model.Stocks;
import com.sierra.inventra.repo.OrderDecisionRepo;
import com.sierra.inventra.repo.PurchaseOrderRepo;
import com.sierra.inventra.repo.RejectRepo;
import com.sierra.inventra.repo.SellOrderRepo;
import com.sierra.inventra.repo.StockRepo;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Date;
import java.util.stream.Collectors;

@Service
@Transactional
public class SMService {

    @Autowired
    private StockRepo stockRepo;

    @Autowired
    private PurchaseOrderRepo purchaseOrderRepo;

    @Autowired
    private SellOrderRepo sellOrderRepo;

    @Autowired
    private RejectRepo RejectRepo;

    @Autowired
    private OrderDecisionRepo orderDecisionRepo;

    @Autowired
    private ModelMapper modelMapper;

    public List<Object> getPendingOrders() {
        List<PurchaseOrders> pendingPurchaseOrders = purchaseOrderRepo.findByStatus("PENDING");
        List<SellOrders> pendingSellOrders = sellOrderRepo.findByStatus("PENDING");

        List<Object> allPendingOrders = new ArrayList<>();

        // Map purchase orders to DTOs with nested objects
        List<PurchaseOrderDto> purchaseDtos = pendingPurchaseOrders.stream().map(order -> {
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
        allPendingOrders.addAll(purchaseDtos);

        // Map sell orders to DTOs with nested objects
        List<SellOrdersDto> sellDtos = pendingSellOrders.stream().map(order -> {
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
        allPendingOrders.addAll(sellDtos);

        return allPendingOrders;
    }

    public List<Object> getRejectedOrders() {
        List<RejectOrders> rejectOrders = RejectRepo.findAll();
        List<Object> allRejectedOrders = new ArrayList<>();

        List<RejectOrdersDto> rejectedDtos = rejectOrders.stream().map(order -> {
            RejectOrdersDto dto = new RejectOrdersDto();
            dto.setRejectId(order.getRejectId());
            dto.setType(RejectOrdersDto.Type.valueOf(order.getOrderType().name()));
            dto.setRejectedBy(order.getRejectedBy ());
            dto.setReason(order.getReason());

            // Set order number based on type
            if (order.getOrderType() == RejectOrders.orderType.P && order.getPurchaseOrder() != null) {
                dto.setPoNumber(order.getPurchaseOrder().getPoNumber());
            } else if (order.getOrderType() == RejectOrders.orderType.S && order.getSellOrder() != null) {
                dto.setSoNumber(order.getSellOrder().getSoNumber());
            }

            return dto;
        }).collect(Collectors.toList());

        allRejectedOrders.addAll(rejectedDtos);
        return allRejectedOrders;
    }

    public String checkOrder(int orderNumber) {
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrderRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).orElse(null);

            if (stock != null) {
                int availableSpace = stock.getMaxStock() - stock.getInStock();
                if (order.getQuantity() <= availableSpace) {
                    return "Stocks levels are sufficient for Purchase Order " + orderNumber;
                } else {
                    return "Purchase Order " + orderNumber + " exceeds available space. Available space: " +
                            availableSpace + ", Order quantity: " + order.getQuantity();
                }
            }
        }

        Optional<SellOrders> optionalSellOrder = sellOrderRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).orElse(null);

            if (stock != null && stock.getInStock() >= order.getQuantity()) {
                return "Stocks levels are sufficient for Sell Order " + orderNumber;
            } else {
                return "Sell Order " + orderNumber + " requires restocking. Current stock: " +
                        (stock != null ? stock.getInStock() : 0) + ", Required: " + order.getQuantity();
            }
        }

        return "Order not found!";
    }

    public String validateOrder(int orderNumber) {
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrderRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            order.setStatus("VALIDATED");
            purchaseOrderRepo.save(order);
            return "Purchase Order " + orderNumber + " has been validated.";
        }

        Optional<SellOrders> optionalSellOrder = sellOrderRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            order.setStatus("VALIDATED");
            sellOrderRepo.save(order);
            return "Sell Order " + orderNumber + " has been validated.";
        }

        return "Order not found!";
    }

    public String createOrderDecision(int orderNumber, String decision) {
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrderRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            OrderDecision orderDecision = new OrderDecision();
            orderDecision.setPurchaseOrder(optionalPurchaseOrder.get());
            orderDecision.setDecision(decision);
            orderDecision.setOrderType(OrderDecision.orderType.P);
            orderDecision.setDate(new Date());
            orderDecisionRepo.save(orderDecision);
            return "Purchase Order Decision: " + decision;
        }

        Optional<SellOrders> optionalSellOrder = sellOrderRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            OrderDecision orderDecision = new OrderDecision();
            orderDecision.setSellOrder(optionalSellOrder.get());
            orderDecision.setDecision(decision);
            orderDecision.setOrderType(OrderDecision.orderType.S);
            orderDecision.setDate(new Date());
            orderDecisionRepo.save(orderDecision);
            return "Sell Order Decision: " + decision;
        }

        return "Order not found!";
    }
}
