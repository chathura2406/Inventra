package com.sierra.inventra.controller;


import com.sierra.inventra.dto.OrderDto;
import com.sierra.inventra.service.SMService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping(value = "api/v1")

public class SMController {

    @Autowired
    private SMService smService;

    @GetMapping("/SalesManager")
    public RedirectView serverHomePage() {
        return new RedirectView("/SMHome.html");
    }

    @GetMapping("/orders/pending")
    public List<OrderDto> getPendingOrders(){
        return smService.getPendingOrders();
    }

    @GetMapping("/orders/rejected")
    public List<OrderDto> getRejectedOrders(){
        return smService.getRejectedOrders();
    }

    @PutMapping("/{poNumber}/validateOrder")
    public String validateOrder(@PathVariable int poNumber) {
        return smService.validateOrder(poNumber);
    }
    @PostMapping("/{poNumber}/createOrderDecision")
    public String createOrderDecision(@PathVariable int poNumber) {
        return smService.createOrderDecision(poNumber);
    }

    @PutMapping("/move-rejected-orders/{poNumber}")
    public String moveRejectedOrders(@PathVariable int poNumber) {
        return smService.moveRejectedOrder(poNumber);
    }

    @DeleteMapping("/delete-rejected-orders/{poNumber}")
    public String deleteRejectedOrders(@PathVariable int poNumber) {
        return smService.deleteRejectedOrder(poNumber);
    }

}
