package com.sierra.inventra.service;

import com.sierra.inventra.model.Orders;
import com.sierra.inventra.model.RejectOrders;
import com.sierra.inventra.repo.OrderRepo;
import com.sierra.inventra.repo.RejectRepo;
import com.sierra.inventra.dto.OrderDto;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class COOService {

    @Autowired
    private OrderRepo orderRepo;

    @Autowired
    private RejectRepo rejectRepo;

    @Autowired
    private ModelMapper modelMapper;

    public List<OrderDto> getValidatedOrders() {
        List<Orders> ValidatedOrders = orderRepo.findByStatus("VALIDATED");
        return modelMapper.map(ValidatedOrders, new TypeToken<List<OrderDto>>() {
        }.getType());
    }

    @Transactional
    public String confirmOrder(int poNumber) {
        Optional<Orders> optionalOrder = orderRepo.findById(poNumber);
        if (optionalOrder.isPresent()) {
            Orders order = optionalOrder.get();
            order.setStatus("CONFIRMED"); // Set status to "CONFIRMED"
            orderRepo.save(order); // Save the updated order
            return "Order " + poNumber + " has been CONFIRMED.";
        } else {
            return "Order not found!";
        }

    }

    public String rejectOrder(int poNumber) {
        Optional<Orders> optionalOrder = orderRepo.findById(poNumber);
        if (optionalOrder.isPresent()) {
            Orders order = optionalOrder.get();
            RejectOrders rejectOrder = modelMapper.map(order, RejectOrders.class);

            rejectOrder.setRejectedBy("COO");
            rejectRepo.save(rejectOrder);

            orderRepo.delete(order); // Delete the rejected order from the database

            return "Order " + poNumber + " has been rejected and removed from records.";
        } else {
            return "Order not found!";
        }
    }
}
