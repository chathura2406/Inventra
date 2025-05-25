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
import java.util.stream.Collectors;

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

        // Map purchase orders to DTOs with nested objects
        List<PurchaseOrdersDto> purchaseDtos = pendingPurchaseOrders.stream().map(order -> {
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
            
            // Map stock fields
            if (order.getItemCode() != null) {
                dto.setItemCode(order.getItemCode().getItemCode());
                dto.setItemName(order.getItemCode().getItemName());
                dto.setMaxStock(order.getItemCode().getMaxStock());
                dto.setInStock(order.getItemCode().getInStock());
            }
            
            return dto;
        }).collect(Collectors.toList());
        allPendingOrders.addAll(sellDtos);

        return allPendingOrders;
    }

    public List<Object> getRejectedOrders() {
        List<RejectedOrders> rejectedOrders = RejectRepo.findAll();
        List<Object> allRejectedOrders = new ArrayList<>();

        List<RejectedOrdersDto> rejectedDtos = rejectedOrders.stream().map(order -> {
            RejectedOrdersDto dto = new RejectedOrdersDto();
            dto.setRejectId(order.getRejectid());
            dto.setType(RejectedOrdersDto.Type.valueOf(order.getType().name()));
            dto.setRejectedBy(order.getRejectedby());
            dto.setReason(order.getReason());
            
            // Set order number based on type
            if (order.getType() == RejectedOrders.Type.PURCHASE && order.getPurchaseOrder() != null) {
                dto.setPoNumber(order.getPurchaseOrder().getPoNumber());
            } else if (order.getType() == RejectedOrders.Type.SELL && order.getSellOrder() != null) {
                dto.setSoNumber(order.getSellOrder().getSoNumber());
            }
            
            return dto;
        }).collect(Collectors.toList());
        
        allRejectedOrders.addAll(rejectedDtos);
        return allRejectedOrders;
    }

    public String checkOrder(int orderNumber) {
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrdersRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).orElse(null);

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

        Optional<SellOrders> optionalSellOrder = sellOrdersRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            Stocks stock = stockRepo.findById(order.getItemCode().getItemCode()).orElse(null);

            if (stock != null && stock.getInStock() >= order.getQuantity()) {
                return "Stock levels are sufficient for Sell Order " + orderNumber;
            } else {
                return "Sell Order " + orderNumber + " requires restocking. Current stock: " +
                        (stock != null ? stock.getInStock() : 0) + ", Required: " + order.getQuantity();
            }
        }

        return "Order not found!";
    }

    public String validateOrder(int orderNumber) {
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrdersRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            PurchaseOrders order = optionalPurchaseOrder.get();
            order.setStatus("VALIDATED");
            purchaseOrdersRepo.save(order);
            return "Purchase Order " + orderNumber + " has been validated.";
        }
    
        Optional<SellOrders> optionalSellOrder = sellOrdersRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            SellOrders order = optionalSellOrder.get();
            order.setStatus("VALIDATED");
            sellOrdersRepo.save(order);
            return "Sell Order " + orderNumber + " has been validated.";
        }
    
        return "Order not found!";
    }

    public String createOrderDecision(int orderNumber, String decision) {
        Optional<PurchaseOrders> optionalPurchaseOrder = purchaseOrdersRepo.findById(orderNumber);
        if (optionalPurchaseOrder.isPresent()) {
            OrderDecision orderDecision = new OrderDecision();
            orderDecision.setPurchaseOrder(optionalPurchaseOrder.get());
            orderDecision.setDecision(decision);
            orderDecision.setType(OrderDecision.Type.PURCHASE);
            orderDecision.setDate(new Date());
            orderDecisionRepo.save(orderDecision);
            return "Purchase Order Decision: " + decision;
        }
    
        Optional<SellOrders> optionalSellOrder = sellOrdersRepo.findById(orderNumber);
        if (optionalSellOrder.isPresent()) {
            OrderDecision orderDecision = new OrderDecision();
            orderDecision.setSellOrder(optionalSellOrder.get());
            orderDecision.setDecision(decision);
            orderDecision.setType(OrderDecision.Type.SELL);
            orderDecision.setDate(new Date());
            orderDecisionRepo.save(orderDecision);
            return "Sell Order Decision: " + decision;
        }
    
        return "Order not found!";
    }
}
