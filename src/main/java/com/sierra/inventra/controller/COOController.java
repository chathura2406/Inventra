package com.sierra.inventra.controller;



import com.sierra.inventra.service.COOService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping(value = "api/v1")

public class COOController {

    @Autowired
    private COOService cooService;

    @GetMapping("/COO")
    public RedirectView serverHomePage() {
        return new RedirectView("/COOHome.html");
    }

    @GetMapping("/orders/validated")
    public List<Object> getValidatedOrders() {
        return cooService.getValidatedOrders();
    }

    @PutMapping("/{orderNumber}/confirm")
    public String confirmOrder(@PathVariable int orderNumber) {
        return cooService.confirmOrder(orderNumber);
    }

    @PutMapping("/{orderNumber}/reject")
    public String rejectOrder(@PathVariable int orderNumber) {
        return cooService.rejectOrder(orderNumber);
    }

    @GetMapping("/orders/{orderNumber}/decision")
    public ResponseEntity<String> getOrderDecision(@PathVariable int orderNumber) {
        String decision = cooService.getOrderDecision(orderNumber);
        return ResponseEntity.ok(decision);
    }
}