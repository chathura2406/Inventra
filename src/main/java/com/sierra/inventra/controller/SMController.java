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

    @GetMapping("/getPendingOrders")
    public List<OrderDto> getPendingOrders(){
        return smService.getPendingOrders();
    }

    @PutMapping("/{poNumber}/validateOrder")
    public String validateOrder(@PathVariable int poNumber) {
        return smService.validateOrder(poNumber);
    }
    @PostMapping("/{poNumber}/createOrderDecision")
    public String createOrderDecision(@PathVariable int poNumber) {
        return smService.createOrderDecision(poNumber);
    }

    @PutMapping("/move-rejected-orders")
    public String moveRejectedOrders() {
        return smService.moveRejectedOrders();
    }

}
