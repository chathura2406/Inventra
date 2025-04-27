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

    public String moveRejectedOrders() {
        List<Orders> rejectedOrders = orderRepo.findByStatus("REJECTED");

        if (rejectedOrders.isEmpty()) {
            return "No rejected orders found.";
        }

        for (Orders order : rejectedOrders) {
            RejectOrders rejected = new RejectOrders();
            rejected.setPoNumber(order.getPoNumber());
            rejected.setQuantity(order.getQuantity());
            rejected.setReason("Rejected by COO");

            RejectRepo.save(rejected);
            orderRepo.delete(order);
        }

        return rejectedOrders.size() + " rejected orders moved successfully.";
    }

}
