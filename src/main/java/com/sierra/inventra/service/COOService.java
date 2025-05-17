package com.sierra.inventra.service;

import com.sierra.inventra.dto.PurchaseOrdersDto;
import com.sierra.inventra.dto.SellOrdersDto;
import com.sierra.inventra.model.ConfirmedOrders;
import com.sierra.inventra.model.OrderDecision;
import com.sierra.inventra.model.PurchaseOrders;
import com.sierra.inventra.model.RejectedOrders;
import com.sierra.inventra.model.SellOrders;
import com.sierra.inventra.repo.*;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class COOService {


    @Autowired
    private RejectedRepo rejectRepo;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PurchaseOrdersRepo purchaseOrdersRepo;

    @Autowired
    private SellOrdersRepo sellOrdersRepo;

    @Autowired
    private ConfirmedOrdersRepo confirmedOrdersRepo;

    @Autowired
    private OrderDecisionRepo orderDecisionRepo;

    public List<Object> getValidatedOrders() {
        // Get validated orders from both tables
        List<PurchaseOrders> validatedPurchaseOrders = purchaseOrdersRepo.findByStatus("VALIDATED");
        List<SellOrders> validatedSellOrders = sellOrdersRepo.findByStatus("VALIDATED");

        List<Object> allValidatedOrders = new ArrayList<>();

        // Map purchase orders to DTOs
        List<PurchaseOrdersDto> purchaseDtos = modelMapper.map(validatedPurchaseOrders,
                new TypeToken<List<PurchaseOrdersDto>>() {}.getType());
        allValidatedOrders.addAll(purchaseDtos);

        // Map sell orders to DTOs
        List<SellOrdersDto> sellDtos = modelMapper.map(validatedSellOrders,
                new TypeToken<List<SellOrdersDto>>() {}.getType());
        allValidatedOrders.addAll(sellDtos);

        return allValidatedOrders;
    }

    @Transactional
    public String confirmOrder(int orderNumber) {
        // First check if it's a purchase order
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrdersRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            order.setStatus("CONFIRMED");
            purchaseOrdersRepo.save(order);

            // Save to confirmed orders table
            ConfirmedOrders confirmed = new ConfirmedOrders();
            confirmed.setPoNumber(order.getPoNumber());
            confirmed.setDate(new Date());
            confirmed.setType(ConfirmedOrders.Type.PURCHASE);
            confirmedOrdersRepo.save(confirmed);

            return "Purchase Order " + orderNumber + " has been CONFIRMED.";
        }

        // If not a purchase order, check if it's a sell order
        Optional<SellOrders> optionalSellOrder = sellOrdersRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            order.setStatus("CONFIRMED");
            sellOrdersRepo.save(order);

            // Save to confirmed orders table
            ConfirmedOrders confirmed = new ConfirmedOrders();
            confirmed.setSoNumber(order.getSoNumber());
            confirmed.setDate(new Date());
            confirmed.setType(ConfirmedOrders.Type.SELL);
            confirmedOrdersRepo.save(confirmed);

            return "Sell Order " + orderNumber + " has been CONFIRMED.";
        }

        return "Order not found!";
    }

    public String rejectOrder(int orderNumber) {
        // First check if it's a purchase order
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrdersRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            order.setStatus("REJECTED");
            purchaseOrdersRepo.save(order);

            // Save to rejected orders table
            RejectedOrders rejected = new RejectedOrders();
            rejected.setPoNumber(order.getPoNumber());
            rejected.setRejectedby("COO");
            rejected.setReason("Rejected by COO");
            rejected.setType(RejectedOrders.Type.PURCHASE);
            rejectRepo.save(rejected);

            return "Purchase Order " + orderNumber + " has been rejected.";
        }

        // If not a purchase order, check if it's a sell order
        Optional<SellOrders> optionalSellOrder = sellOrdersRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            order.setStatus("REJECTED");
            sellOrdersRepo.save(order);

            // Save to rejected orders table
            RejectedOrders rejected = new RejectedOrders();
            rejected.setSoNumber(order.getSoNumber());
            rejected.setRejectedby("COO");
            rejected.setReason("Rejected by COO");
            rejected.setType(RejectedOrders.Type.SELL);
            rejectRepo.save(rejected);

            return "Sell Order " + orderNumber + " has been rejected.";
        }

        return "Order not found!";
    }

    public String getOrderDecision(int orderNumber) {
        // First check if it's a purchase order
        Optional<OrderDecision> purchaseDecision = orderDecisionRepo.findByPoNumber(orderNumber);
        if (purchaseDecision.isPresent()) {
            return purchaseDecision.get().getDecision();
        }

        // If not a purchase order, check if it's a sell order
        Optional<OrderDecision> sellDecision = orderDecisionRepo.findBySoNumber(orderNumber);
        if (sellDecision.isPresent()) {
            return sellDecision.get().getDecision();
        }

        return "No decision available";
    }
}
