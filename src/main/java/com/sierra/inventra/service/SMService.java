package com.sierra.inventra.service;


import com.sierra.inventra.dto.PurchaseOrdersDto;
import com.sierra.inventra.dto.SellOrdersDto;
import com.sierra.inventra.dto.RejectedOrdersDto;
import com.sierra.inventra.model.OrderDecision;
import com.sierra.inventra.model.PurchaseOrders;
import com.sierra.inventra.model.SellOrders;
import com.sierra.inventra.model.RejectedOrders;
import com.sierra.inventra.model.Stocks;
import com.sierra.inventra.repo.OrderDecisionRepo;
import com.sierra.inventra.repo.PurchaseOrdersRepo;
import com.sierra.inventra.repo.RejectedRepo;
import com.sierra.inventra.repo.SellOrdersRepo;
import com.sierra.inventra.repo.StockRepo;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.ArrayList;
import java.util.Date;

@Service
@Transactional
public class SMService {

    @Autowired
    private StockRepo stockRepo;

    @Autowired
    private PurchaseOrdersRepo purchaseOrdersRepo;

    @Autowired
    private SellOrdersRepo sellOrdersRepo;

    @Autowired
    private RejectedRepo RejectRepo;

    @Autowired
    private OrderDecisionRepo orderDecisionRepo;

    @Autowired
    private ModelMapper modelMapper;

    public List<Object> getPendingOrders() {
        List<PurchaseOrders> pendingPurchaseOrders = purchaseOrdersRepo.findByStatus("PENDING");
        List<SellOrders> pendingSellOrders = sellOrdersRepo.findByStatus("PENDING");

        List<Object> allPendingOrders = new ArrayList<>();

        // Map purchase orders
        List<PurchaseOrdersDto> purchaseDtos = modelMapper.map(pendingPurchaseOrders,
                new TypeToken<List<PurchaseOrdersDto>>() {}.getType());
        allPendingOrders.addAll(purchaseDtos);

        // Map sell orders
        List<SellOrdersDto> sellDtos = modelMapper.map(pendingSellOrders,
                new TypeToken<List<SellOrdersDto>>() {}.getType());
        allPendingOrders.addAll(sellDtos);

        return allPendingOrders;
    }



    public List<Object> getRejectedOrders() {
        List<RejectedOrders> rejectedOrders = RejectRepo.findAll();

        List<Object> allRejectedOrders = new ArrayList<>();

        // Map rejected orders to DTOs
        List<RejectedOrdersDto> rejectedDtos = modelMapper.map(rejectedOrders,
                new TypeToken<List<RejectedOrdersDto>>() {}.getType());
        allRejectedOrders.addAll(rejectedDtos);

        return allRejectedOrders;
    }




    public String checkOrder(int orderNumber) {
        // First check if it's a purchase order
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrdersRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            Stocks stock = stockRepo.findById(order.getItemCode()).orElse(null);

            if (stock != null) {
                int availableSpace = stock.getMaxStock() - stock.getInStock();
                if (order.getQuantity() <= availableSpace) {
                    return "Stock levels are sufficient for Purchase Order " + orderNumber;
                } else {
                    return "Purchase Order " + orderNumber + " exceeds available space. Available space: " +
                            availableSpace + ", Order quantity: " + order.getQuantity();
                }
            }
        }

        // If not a purchase order, check if it's a sell order
        Optional<SellOrders> optionalSellOrder = sellOrdersRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            Stocks stock = stockRepo.findById(order.getItemCode()).orElse(null);

            if (stock != null && stock.getInStock() >= order.getQuantity()) {
                return "Stock levels are sufficient for Sell Order " + orderNumber;
            } else {
                return "Sell Order " + orderNumber + " requires restocking. Current stock: " +
                        (stock != null ? stock.getInStock() : 0) + ", Required: " + order.getQuantity();
            }
        }

        return "Order not found!";
    }

    public String validateOrder(int orderNumber, String decision) {
        // First check if it's a purchase order
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrdersRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            order.setStatus("VALIDATED");
            purchaseOrdersRepo.save(order);

            // Save the decision
            OrderDecision orderDecision = new OrderDecision();
            orderDecision.setPoNumber(order.getPoNumber());
            orderDecision.setDecision(decision);
            orderDecision.setType(OrderDecision.Type.PURCHASE);
            orderDecision.setDate(new Date());
            orderDecisionRepo.save(orderDecision);

            return "Purchase Order " + orderNumber + " has been validated with decision: " + decision;
        }

        // If not a purchase order, check if it's a sell order
        Optional<SellOrders> optionalSellOrder = sellOrdersRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            order.setStatus("VALIDATED");
            sellOrdersRepo.save(order);

            // Save the decision
            OrderDecision orderDecision = new OrderDecision();
            orderDecision.setSoNumber(order.getSoNumber());
            orderDecision.setDecision(decision);
            orderDecision.setType(OrderDecision.Type.SELL);
            orderDecision.setDate(new Date());
            orderDecisionRepo.save(orderDecision);

            return "Sell Order " + orderNumber + " has been validated with decision: " + decision;
        }

        return "Order not found!";
    }

    public String createOrderDecision(int orderNumber) {
        // First check if it's a purchase order
        Optional<OrderDecision> purchaseDecision = orderDecisionRepo.findByPoNumber(orderNumber);
        if (purchaseDecision.isPresent()) {
            OrderDecision decision = purchaseDecision.get();
            return "Purchase Order Decision: " + decision.getDecision();
        }

        // If not a purchase order, check if it's a sell order
        Optional<OrderDecision> sellDecision = orderDecisionRepo.findBySoNumber(orderNumber);
        if (sellDecision.isPresent()) {
            OrderDecision decision = sellDecision.get();
            return "Sell Order Decision: " + decision.getDecision();
        }

        return "No decision recorded for order " + orderNumber;
    }




}
