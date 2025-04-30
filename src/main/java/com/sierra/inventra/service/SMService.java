package com.sierra.inventra.service;


import com.sierra.inventra.dto.OrderDto;
import com.sierra.inventra.model.OrderDecision;
import com.sierra.inventra.model.Orders;
import com.sierra.inventra.model.RejectOrders;
import com.sierra.inventra.model.Stocks;
import com.sierra.inventra.repo.OrderDecisionRepo;
import com.sierra.inventra.repo.OrderRepo;
import com.sierra.inventra.repo.RejectRepo;
import com.sierra.inventra.repo.StockRepo;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SMService {

    @Autowired
    private StockRepo stockRepo;

    @Autowired
    private OrderRepo orderRepo;

    @Autowired
    private RejectRepo RejectRepo;

    @Autowired
    private OrderDecisionRepo orderDecisionRepo;

    @Autowired
    private ModelMapper modelMapper;

    public List<OrderDto> getPendingOrders() {
        List<Orders> pendingOrders = orderRepo.findByStatus("PENDING");
        return modelMapper.map(pendingOrders, new TypeToken<List<OrderDto>>() {
        }.getType());
    }

    

    public List<OrderDto> getRejectedOrders() {
        List<Orders> rejectedOrders = orderRepo.findByStatus("REJECTED");
        return modelMapper.map(rejectedOrders, new TypeToken<List<OrderDto>>() {}.getType());
    }




    public String validateOrder(int poNumber) {
        Optional<Orders> optionalOrder = orderRepo.findById(poNumber);
        if (optionalOrder.isPresent()) {
            Orders order = optionalOrder.get();
            Stocks stock = stockRepo.findById(order.getItemCode()).orElse(null);

            if (stock != null && stock.getInStock() >= order.getQuantity()) {
                order.setStatus("VALIDATED");
                orderRepo.save(order);

                OrderDecision orderDecision = new OrderDecision();
                orderDecision.setPoNumber(poNumber);
                orderDecision.setDecision("VALIDATED");
                orderDecision.setReason("Stock available");
                orderDecisionRepo.save(orderDecision);

                return "Order " + poNumber + " has been validated.";
            } else {
                order.setStatus("NEEDS_RESTOCK");
                orderRepo.save(order);

                OrderDecision orderDecision = new OrderDecision();
                orderDecision.setPoNumber(poNumber);
                orderDecision.setDecision("NEEDS_RESTOCK");
                orderDecision.setReason("Insufficient stock");
                orderDecisionRepo.save(orderDecision);

                return "Order " + poNumber + " requires restocking.";
            }
        } else {
            return "Order not found!";
        }
    }

    public String createOrderDecision(int poNumber) {
        Optional<OrderDecision> decision = orderDecisionRepo.findById(poNumber);
        if (decision.isPresent()) {
            return "Order Decision: " + decision.get().getDecision() + " - " + decision.get().getReason();
        } else return "No decision recorded for order " + poNumber;
    }
   

    public String moveRejectedOrder(int poNumber) {
        Optional<Orders> optionalOrder = orderRepo.findById(poNumber);
        if (optionalOrder.isPresent() && "REJECTED".equals(optionalOrder.get().getStatus())) {
            Orders order = optionalOrder.get();
            RejectOrders rejected = new RejectOrders();
            rejected.setPoNumber(order.getPoNumber());
            rejected.setQuantity(order.getQuantity());
            rejected.setReason("Rejected by COO");
            rejected.setStatus("DELETED"); 
            RejectRepo.save(rejected);
            return "Order " + poNumber + " moved to rejected orders.";
        } else {
            return "Rejected order not found!";
        }
    }

    public String deleteRejectedOrder(int poNumber) {
        Optional<Orders> optionalOrder = orderRepo.findById(poNumber);
        if (optionalOrder.isPresent() && "REJECTED".equals(optionalOrder.get().getStatus())) {
            orderRepo.delete(optionalOrder.get());
            return "Order " + poNumber + " deleted from orders.";
        } else {
            return "Rejected order not found!";
        }
    }

}
