package com.sierra.inventra.controller;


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
    public List<Object> getPendingOrders() {
        return smService.getPendingOrders();
    }

    @GetMapping("/orders/rejected")
    public List<Object> getRejectedOrders() {
        return smService.getRejectedOrders();
    }

    @PutMapping("/{orderNumber}/checkOrder")
    public String checkOrder(@PathVariable int orderNumber) {
        return smService.checkOrder(orderNumber);
    }

    @PutMapping("/{orderNumber}/validateOrder")
    public String validateOrder(@PathVariable int orderNumber, @RequestParam String decision) {
        return smService.validateOrder(orderNumber, decision);
    }

    @GetMapping("/{orderNumber}/createOrderDecision")
    public String createOrderDecision(@PathVariable int orderNumber) {
        return smService.createOrderDecision(orderNumber);
    }



}
