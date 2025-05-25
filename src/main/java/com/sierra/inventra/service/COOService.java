package com.sierra.inventra.service;

import com.sierra.inventra.dto.PurchaseOrdersDto;
import com.sierra.inventra.dto.SellOrdersDto;
import com.sierra.inventra.model.ConfirmedOrders;
import com.sierra.inventra.model.OrderDecision;
import com.sierra.inventra.model.PurchaseOrders;
import com.sierra.inventra.model.RejectedOrders;
import com.sierra.inventra.model.SellOrders;
import com.sierra.inventra.repo.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class COOService {

    @Autowired
    private RejectedRepo rejectRepo;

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

        // Map purchase orders to DTOs with nested objects
        List<PurchaseOrdersDto> purchaseDtos = validatedPurchaseOrders.stream().map(order -> {
            PurchaseOrdersDto dto = new PurchaseOrdersDto();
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
            
            // Map stock fields
            if (order.getItemCode() != null) {
                dto.setItemCode(order.getItemCode().getItemCode());
                dto.setItemName(order.getItemCode().getItemName());
                dto.setMaxStock(order.getItemCode().getMaxStock());
                dto.setInStock(order.getItemCode().getInStock());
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
            
            // Map stock fields
            if (order.getItemCode() != null) {
                dto.setItemCode(order.getItemCode().getItemCode());
                dto.setItemName(order.getItemCode().getItemName());
                dto.setMaxStock(order.getItemCode().getMaxStock());
                dto.setInStock(order.getItemCode().getInStock());
            }
            
            return dto;
        }).collect(Collectors.toList());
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
            confirmed.setPurchaseOrder(order);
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
            confirmed.setSellorder(order);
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
            rejected.setPurchaseOrder(order);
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
            rejected.setSellOrder(order);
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
